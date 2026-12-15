package com.jasper.mb.support;

import org.apache.ibatis.session.ResultContext;
import org.apache.ibatis.session.ResultHandler;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 知识点：自定义 {@link ResultHandler}。
 *
 * <p>MyBatis 每处理完一行结果就回调 {@link #handleResult(ResultContext)}，
 * 不会构造 List，适合大结果集流式导出。接口方法返回 void 且参数是 ResultHandler 时，
 * MapperMethod 会自动把它识别成结果处理器而不是 SQL 参数。</p>
 *
 * <p>坑：{@code safeResultHandlerEnabled=true} 时带自定义 ResultHandler 的查询
 * 不写二级缓存；{@code safeRowBoundsEnabled=true} 时还会禁止 RowBounds + ResultHandler 组合。</p>
 */
public class CollectingResultHandler<T> implements ResultHandler<T> {

    private final List<T> rows = new ArrayList<>();

    @Override
    public void handleResult(ResultContext<? extends T> context) {
        rows.add(context.getResultObject());
    }

    public List<T> rows() {
        return Collections.unmodifiableList(rows);
    }

    public int size() {
        return rows.size();
    }
}
