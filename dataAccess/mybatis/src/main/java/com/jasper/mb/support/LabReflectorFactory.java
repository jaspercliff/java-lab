package com.jasper.mb.support;

import org.apache.ibatis.reflection.DefaultReflectorFactory;
import org.apache.ibatis.reflection.Reflector;

/**
 * 知识点：自定义 {@code ReflectorFactory}（{@code <reflectorFactory>} 节点）。
 *
 * <p>Reflector 缓存了类的 getter/setter/字段元数据，是自动映射与 MetaObject 的基础。
 * 这里继承默认实现并计数，说明「Configuration 里四大对象之外还有反射层扩展点」。</p>
 */
public class LabReflectorFactory extends DefaultReflectorFactory {

    private static final java.util.concurrent.atomic.AtomicInteger FIND_COUNT =
            new java.util.concurrent.atomic.AtomicInteger();

    @Override
    public Reflector findForClass(Class<?> type) {
        FIND_COUNT.incrementAndGet();
        return super.findForClass(type);
    }

    public static int findCount() {
        return FIND_COUNT.get();
    }

    public static void reset() {
        FIND_COUNT.set(0);
    }
}
