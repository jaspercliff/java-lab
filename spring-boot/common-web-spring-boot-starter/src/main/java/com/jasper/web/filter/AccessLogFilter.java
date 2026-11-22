package com.jasper.web.filter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.jasper.monitor.TimeTracker;
import com.jasper.security.core.SensitiveFieldMatcher;
import com.jasper.security.core.SensitiveTextMasker;
import com.jasper.web.config.properties.AccessLogProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.slf4j.MDC;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.StringJoiner;

/**
 * 访问日志过滤器：请求一进入就打印入站日志（method、target、traceId），
 * 请求结束时再打印完整日志（脱敏后的 path variable 与 query、请求体、状态码、响应体、耗时、traceId）；
 * 两条日志通过 traceId 关联，慢请求或 5xx 的结束日志提升为 WARN。
 *
 * <p>请求/响应体通过 {@link ContentCachingRequestWrapper} / {@link ContentCachingResponseWrapper}
 * 缓存，避免消费掉下游流；响应体在 finally 中 {@code copyBodyToResponse()} 写回，
 * 保证业务响应不因日志而丢失。
 *
 * <p>path variable 的判断：Filter 在 DispatcherServlet 之前执行，进入时无法得知变量名，
 * 因此在 {@code doFilter} 之后读取 {@link HandlerMapping#BEST_MATCHING_PATTERN_ATTRIBUTE}
 * （如 {@code /user/{phone}}）与 {@link HandlerMapping#URI_TEMPLATE_VARIABLES_ATTRIBUTE}
 * （变量名→值），按变量名用 {@link SensitiveFieldMatcher} 脱敏后渲染回模板。
 * 入站阶段拿不到这些属性，改由 {@link SensitiveTextMasker} 对裸手机号/身份证做兜底脱敏。
 *
 * <p>脱敏规则与日志 Converter、校验异常共用同一份 {@link SensitiveFieldMatcher} 配置。
 */
@Slf4j
@RequiredArgsConstructor
public class AccessLogFilter extends OncePerRequestFilter {

    private static final String EMPTY = "";
    private static final String ACCESS_TRACKER_NAME = "access";
    /** 入站日志：请求一进入即打印，卡住/超长请求也能立刻看到，与结束日志靠 traceId 关联。 */
    private static final String ACCESS_START_LOG_PATTERN = "access start method={} target={} traceId={}";
    /** 结束日志：完整记录脱敏后的 target、请求体、状态、响应体与耗时。 */
    private static final String ACCESS_LOG_PATTERN =
            "access method={} target={} requestBody={} status={} responseBody={} cost={}ms traceId={}";

    private static final String PATH_VARIABLE_START = "{";
    private static final String PATH_VARIABLE_END = "}";
    private static final String QUERY_STRING_PREFIX = "?";
    private static final String QUERY_PARAM_SEPARATOR = "&";
    private static final String QUERY_VALUE_SEPARATOR = "=";
    private static final String QUERY_VALUE_MULTI_SEPARATOR = ",";
    private static final String MULTIPART_CONTENT_TYPE_PREFIX = "multipart/";
    private static final String CHARSET_PARAM_PREFIX = "charset=";
    private static final String DOUBLE_QUOTE = "\"";
    private static final String CONTENT_TYPE_SEPARATOR = ";";
    private static final String JSON_CONTENT_HINT = "json";
    private static final String JSON_OBJECT_START = "{";
    private static final String JSON_ARRAY_START = "[";
    private static final int SERVER_ERROR_STATUS = 500;

    private final AccessLogProperties properties;
    private final SensitiveFieldMatcher sensitiveMatcher;
    private final ObjectMapper objectMapper;

    public AccessLogFilter(AccessLogProperties properties, SensitiveFieldMatcher sensitiveMatcher) {
        this(properties, sensitiveMatcher, new ObjectMapper());
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        TimeTracker tracker = TimeTracker.silent(ACCESS_TRACKER_NAME);

        ContentCachingRequestWrapper cachedRequest = properties.includeRequestBody()
                ? new ContentCachingRequestWrapper(request, properties.maxBodyLength())
                : null;
        ContentCachingResponseWrapper cachedResponse = properties.includeResponseBody()
                ? new ContentCachingResponseWrapper(response)
                : null;

        HttpServletRequest upstreamRequest = cachedRequest == null ? request : cachedRequest;
        HttpServletResponse upstreamResponse = cachedResponse == null ? response : cachedResponse;

        // 请求一进来就打印，卡住或超长请求也能立刻看到 method、target 与 traceId
        if (properties.logOnEntry()) {
            logStart(request);
        }

        try {
            filterChain.doFilter(upstreamRequest, upstreamResponse);
        } finally {
            try {
                String requestBody = cachedRequest == null ? EMPTY : readRequestBody(cachedRequest);
                String responseBody = cachedResponse == null ? EMPTY : readResponseBody(cachedResponse);
                logAccess(request, response, requestBody, responseBody, tracker.elapsedMillis());
            } finally {
                // 必须写回，否则业务响应体丢失
                if (cachedResponse != null) {
                    cachedResponse.copyBodyToResponse();
                }
                tracker.close();
            }
        }
    }

    /** 入站日志：method、target、traceId 在进入过滤器时即可获得。 */
    private void logStart(HttpServletRequest request) {
        log.info(ACCESS_START_LOG_PATTERN,
                request.getMethod(), startTarget(request), MDC.get(properties.mdcKey()));
    }

    /**
     * 入站阶段的 target：此时 MVC 尚未写入 path variable 属性，按文本规则兜底脱敏。
     * query 直接取 {@code getQueryString()}，避免读 {@code getParameterMap()} 提前触发 form body 解析。
     */
    private String startTarget(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String query = request.getQueryString();
        return textMasker().mask(query == null ? uri : uri + QUERY_STRING_PREFIX + query);
    }

    private void logAccess(HttpServletRequest request, HttpServletResponse response,
                           String requestBody, String responseBody, long cost) {
        int status = response.getStatus();
        String traceId = MDC.get(properties.mdcKey());
        Object[] args = {
                request.getMethod(), target(request), requestBody, status,
                responseBody, cost, traceId
        };
        if (cost >= properties.slowThresholdMs() || status >= SERVER_ERROR_STATUS) {
            log.warn(ACCESS_LOG_PATTERN, args);
        } else {
            log.info(ACCESS_LOG_PATTERN, args);
        }
    }

    /** 渲染后的 target：path variable 与 query 参数均已脱敏，便于单测覆盖。 */
    public String target(HttpServletRequest request) {
        String uri = request.getRequestURI();
        Object pattern = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        Object variables = request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);

        if (pattern instanceof String patternText && variables instanceof Map<?, ?> vars && !vars.isEmpty()) {
            String rendered = patternText;
            for (Map.Entry<?, ?> entry : vars.entrySet()) {
                String name = String.valueOf(entry.getKey());
                Object value = entry.getValue();
                String masked = String.valueOf(sensitiveMatcher.mask(name, value == null ? null : value.toString()));
                rendered = rendered.replace(PATH_VARIABLE_START + name + PATH_VARIABLE_END, masked);
            }
            uri = rendered;
        }
        return uri + querySuffix(request);
    }

    /** 便于单测覆盖查询参数脱敏规则。 */
    public String querySuffix(HttpServletRequest request) {
        // multipart 请求读取 parameterMap 可能提前触发解析，这里只记录 URI
        String contentType = request.getContentType();
        if (contentType != null && contentType.toLowerCase(Locale.ROOT).startsWith(MULTIPART_CONTENT_TYPE_PREFIX)) {
            return EMPTY;
        }
        Map<String, String[]> params = request.getParameterMap();
        if (params == null || params.isEmpty()) {
            return EMPTY;
        }
        // 分隔符：前缀和后缀
        StringJoiner joiner = new StringJoiner(QUERY_PARAM_SEPARATOR, QUERY_STRING_PREFIX, EMPTY);
        params.forEach((name, values) -> {
            String value = values == null || values.length == 0
                    ? EMPTY
                    : String.join(QUERY_VALUE_MULTI_SEPARATOR, values);
            joiner.add(name + QUERY_VALUE_SEPARATOR + sensitiveMatcher.mask(name, value));
        });
        return joiner.toString();
    }

    private String readRequestBody(ContentCachingRequestWrapper request) {
        return readBody(request.getContentAsByteArray(), request.getCharacterEncoding(), request.getContentType());
    }

    private String readResponseBody(ContentCachingResponseWrapper response) {
        return readBody(response.getContentAsByteArray(), response.getCharacterEncoding(), response.getContentType());
    }

    private String readBody(byte[] content, String encoding, String contentType) {
        if (content.length == 0) {
            return EMPTY;
        }
        Charset charset = resolveCharset(encoding, contentType);
        int length = Math.min(content.length, properties.maxBodyLength());
        String body = new String(content, 0, length, charset);
        return maskBody(body, contentType);
    }

    /**
     * 解析 body 字符集。Servlet 容器在响应未显式设置 charset 时，
     * getCharacterEncoding() 默认返回 ISO-8859-1，而 Spring MVC 的 Jackson 消息转换器
     * 固定按 UTF-8 写出 JSON（Content-Type 为 application/json，不带 charset 参数），
     * 直接用容器返回值解码会把中文解成乱码。
     *
     * <p>优先级：Content-Type 显式 charset &gt; JSON 固定 UTF-8 &gt; 非容器默认的 encoding &gt; UTF-8。
     */
    private static Charset resolveCharset(String encoding, String contentType) {
        if (contentType != null) {
            Charset declared = declaredCharset(contentType);
            if (declared != null) {
                return declared;
            }
            if (contentType.toLowerCase(Locale.ROOT).contains(JSON_CONTENT_HINT)) {
                return StandardCharsets.UTF_8;
            }
        }
        Charset resolved = charset(encoding);
        return StandardCharsets.ISO_8859_1.equals(resolved) ? StandardCharsets.UTF_8 : resolved;
    }

    /** 从 Content-Type 中解析 charset 参数，形如 {@code application/json;charset=UTF-8}。 */
    private static Charset declaredCharset(String contentType) {
        for (String part : contentType.split(CONTENT_TYPE_SEPARATOR)) {
            String trimmed = part.trim();
            if (trimmed.toLowerCase(Locale.ROOT).startsWith(CHARSET_PARAM_PREFIX)) {
                return charset(trimmed.substring(CHARSET_PARAM_PREFIX.length()).replace(DOUBLE_QUOTE, EMPTY).trim());
            }
        }
        return null;
    }

    private String maskBody(String body, String contentType) {
        String trimmed = body.trim();
        boolean json = (contentType != null && contentType.toLowerCase(Locale.ROOT).contains(JSON_CONTENT_HINT))
                || trimmed.startsWith(JSON_OBJECT_START) || trimmed.startsWith(JSON_ARRAY_START);
        if (json) {
            try {
                JsonNode root = objectMapper.readTree(body);
                maskJsonNode(root);
                return objectMapper.writeValueAsString(root);
            } catch (IOException e) {
                // 截断可能导致 JSON 不完整，退化为文本规则兜底
                return textMasker().mask(body);
            }
        }
        return textMasker().mask(body);
    }

    private SensitiveTextMasker textMasker() {
        return new SensitiveTextMasker(sensitiveMatcher);
    }

    /** 递归按字段名脱敏 JSON 节点；数组与普通对象均可覆盖。 */
    private void maskJsonNode(JsonNode node) {
        if (node instanceof ObjectNode objectNode) {
            // Jackson 2.19+ 用 properties() 替代已弃用的 fields()
            for (Map.Entry<String, JsonNode> entry : objectNode.properties()) {
                JsonNode value = entry.getValue();
                if (value.isObject() || value.isArray()) {
                    maskJsonNode(value);
                } else if (value.isTextual()) {
                    Object masked = sensitiveMatcher.mask(entry.getKey(), value.asText());
                    objectNode.put(entry.getKey(), String.valueOf(masked));
                }
            }
        } else if (node instanceof ArrayNode arrayNode) {
            for (JsonNode child : arrayNode) {
                maskJsonNode(child);
            }
        }
    }

    private static Charset charset(String encoding) {
        if (encoding == null || encoding.isBlank()) {
            return StandardCharsets.UTF_8;
        }
        try {
            return Charset.forName(encoding);
        } catch (Exception e) {
            return StandardCharsets.UTF_8;
        }
    }
}
