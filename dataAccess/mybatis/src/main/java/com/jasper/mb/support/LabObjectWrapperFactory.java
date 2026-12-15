package com.jasper.mb.support;

import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.wrapper.ObjectWrapper;
import org.apache.ibatis.reflection.wrapper.ObjectWrapperFactory;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * 知识点：自定义 {@code ObjectWrapperFactory}（{@code <objectWrapperFactory>} 节点）。
 *
 * <p>它决定「对某个对象是否使用自定义 ObjectWrapper」。本类刻意让
 * {@link #hasWrapperFor(Object)} 恒返回 {@code false}，从而不破坏 MyBatis 默认的
 * BeanWrapper/MapWrapper 行为，只做调用计数（用于断言扩展点确实被触发）。</p>
 *
 * <p>坑：如果 {@code hasWrapperFor} 返回 true 但 {@code getWrapperFor} 实现不完整，
 * 所有属性读写都会走你的 wrapper，极易造成映射全部失效。</p>
 */
public class LabObjectWrapperFactory implements ObjectWrapperFactory {

    private static final AtomicInteger CHECK_COUNT = new AtomicInteger();

    @Override
    public boolean hasWrapperFor(Object object) {
        CHECK_COUNT.incrementAndGet();
        return false;
    }

    @Override
    public ObjectWrapper getWrapperFor(MetaObject metaObject, Object object) {
        throw new UnsupportedOperationException("本教学示例不提供自定义 ObjectWrapper");
    }

    public static int checkCount() {
        return CHECK_COUNT.get();
    }

    public static void reset() {
        CHECK_COUNT.set(0);
    }
}
