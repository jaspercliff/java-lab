package com.jasper.mb.plugin;

import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Plugin;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 知识点：{@code @Intercepts/@Signature} 拦截 {@code Executor}（四大可拦截对象之一）。
 *
 * <p>四大可拦截对象：{@code Executor}、{@code StatementHandler}、
 * {@code ParameterHandler}、{@code ResultSetHandler}。签名必须<strong>精确匹配
 * 方法名 + 参数类型</strong>：Executor.query 有 4 参和 6 参两个重载，写错 args 就
 * 匹配不到（不报错但插件静默失效，是最常见的坑）。</p>
 *
 * <p>本插件打印 {@link BoundSql}（最终拼好的 SQL + ParameterMapping）与耗时，
 * 并分别统计 query / update 次数，供测试真正断言。</p>
 *
 * <p>{@link #plugin(Object)} 显式调用 {@code Plugin.wrap}，演示 JDK 动态代理链：
 * 只有签名匹配的方法才会进入 {@code intercept}，其余方法直接透传。</p>
 */
@Intercepts({
        @Signature(
                type = Executor.class,
                method = "query",
                args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class}),
        @Signature(
                type = Executor.class,
                method = "update",
                args = {MappedStatement.class, Object.class})
})
public class SqlCostPlugin implements Interceptor {

    private static final AtomicInteger QUERY_COUNT = new AtomicInteger();
    private static final AtomicInteger UPDATE_COUNT = new AtomicInteger();
    private static final List<String> SQL_LOG = Collections.synchronizedList(new ArrayList<>());

    private long slowThresholdMs;

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        Object[] args = invocation.getArgs();
        MappedStatement ms = (MappedStatement) args[0];
        Object parameter = args[1];
        BoundSql boundSql = ms.getBoundSql(parameter);
        String method = invocation.getMethod().getName();

        PluginTrace.add("SqlCostPlugin:before:" + method);
        long start = System.nanoTime();
        try {
            return invocation.proceed();
        } finally {
            long costMs = (System.nanoTime() - start) / 1_000_000;
            String sql = boundSql.getSql().replaceAll("\\s+", " ").trim();
            String flag = costMs >= slowThresholdMs ? "SLOW" : "OK";
            SQL_LOG.add(String.format("[%s/%s] id=%s cost=%dms sql=%s mappings=%s",
                    method, flag, ms.getId(), costMs, sql, boundSql.getParameterMappings()));
            if ("query".equals(method)) {
                QUERY_COUNT.incrementAndGet();
            } else {
                UPDATE_COUNT.incrementAndGet();
            }
            PluginTrace.add("SqlCostPlugin:after:" + method);
        }
    }

    /** 知识点：Plugin.wrap 生成 JDK 动态代理；多个插件层层包装形成责任链。 */
    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }

    @Override
    public void setProperties(Properties properties) {
        this.slowThresholdMs = Long.parseLong(properties.getProperty("slowThresholdMs", "0"));
    }

    public static int queryCount() {
        return QUERY_COUNT.get();
    }

    public static int updateCount() {
        return UPDATE_COUNT.get();
    }

    public static List<String> sqlLog() {
        synchronized (SQL_LOG) {
            return new ArrayList<>(SQL_LOG);
        }
    }

    public static void reset() {
        QUERY_COUNT.set(0);
        UPDATE_COUNT.set(0);
        SQL_LOG.clear();
    }
}
