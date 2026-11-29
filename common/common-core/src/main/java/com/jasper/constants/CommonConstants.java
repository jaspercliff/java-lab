package com.jasper.constants;

/**
 * Cross-module string constants.
 *
 * <p>Shared literal values must be declared here instead of being repeated across modules.
 */
public final class CommonConstants {

    public static final String UTF_8 = "UTF-8";
    public static final String EMPTY = "";
    public static final String SPACE = " ";
    public static final String HYPHEN = "-";
    public static final String SLASH = "/";
    public static final String DOT = ".";

    /** MDC key used by the trace starter and propagated into ApiResult. */
    public static final String TRACE_ID = "traceId";

    /** HTTP header carrying the trace id. */
    public static final String TRACE_HEADER = "X-Trace-Id";

    public static final String DEFAULT_TRACE_HEADER = TRACE_HEADER;

    private CommonConstants() {}
}
