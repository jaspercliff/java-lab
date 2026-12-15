package com.jasper.mb.plugin;

import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.executor.resultset.ResultSetHandler;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Plugin;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;

import java.sql.Connection;
import java.sql.Statement;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 知识点：一个插件同时拦截三大对象，展示「一次查询经过哪些阶段」：
 *
 * <pre>
 *   Executor.query  → StatementHandler.prepare(Connection,Integer)
 *                   → ParameterHandler（本例未拦）
 *                   → ResultSetHandler.handleResultSets(Statement)
 * </pre>
 *
 * <p>本插件在 {@code <plugins>} 里<strong>后于</strong> SqlCostPlugin 配置，所以
 * 对 Executor.query 而言它包在外层：before 先执行、after 后执行，见 PluginTrace。</p>
 *
 * <p>坑：{@code StatementHandler.prepare} 的第二个参数是 {@code Integer}
 * （transactionTimeout），写成 {@code int.class} 会匹配不到重载；一级缓存命中时
 * 根本不会走到 prepare / handleResultSets，计数会小于 query 计数。</p>
 */
@Intercepts({
        @Signature(
                type = Executor.class,
                method = "query",
                args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class}),
        @Signature(
                type = StatementHandler.class,
                method = "prepare",
                args = {Connection.class, Integer.class}),
        @Signature(
                type = ResultSetHandler.class,
                method = "handleResultSets",
                args = {Statement.class})
})
public class StatementStagePlugin implements Interceptor {

    private static final AtomicInteger PREPARE_COUNT = new AtomicInteger();
    private static final AtomicInteger RESULT_SET_COUNT = new AtomicInteger();

    private String label = "stage";

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        String method = invocation.getMethod().getName();
        PluginTrace.add("StatementStagePlugin:before:" + method);
        try {
            Object result = invocation.proceed();
            if ("prepare".equals(method)) {
                PREPARE_COUNT.incrementAndGet();
            } else if ("handleResultSets".equals(method)) {
                RESULT_SET_COUNT.incrementAndGet();
            }
            return result;
        } finally {
            PluginTrace.add("StatementStagePlugin:after:" + method);
        }
    }

    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }

    @Override
    public void setProperties(Properties properties) {
        this.label = properties.getProperty("label", "stage");
    }

    public String getLabel() {
        return label;
    }

    public static int prepareCount() {
        return PREPARE_COUNT.get();
    }

    public static int resultSetCount() {
        return RESULT_SET_COUNT.get();
    }

    public static void reset() {
        PREPARE_COUNT.set(0);
        RESULT_SET_COUNT.set(0);
    }
}
