package com.jasper.mb.support;

import org.apache.ibatis.reflection.factory.DefaultObjectFactory;

import java.util.List;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 知识点：自定义 {@code ObjectFactory}（{@code <objectFactory>} 节点）。
 *
 * <p>MyBatis 在创建结果对象、参数对象时都会经过 ObjectFactory。这里继承默认实现并
 * 计数，用来证明「每条结果行的对象都是由 ObjectFactory 造出来的」。
 * 覆盖 {@code create(type, argTypes, args)} 这一路是为了覆盖 {@code <constructor>} 映射。</p>
 *
 * <p>坑：{@code <objectFactory>} 里的 {@code <property>} <strong>不是</strong>反射调用
 * {@code setTag(...)}，而是 XMLConfigBuilder 把子节点收成 {@link Properties} 后调用
 * {@link #setProperties(Properties)}。只写 setter、不重写 setProperties 的话，
 * 属性值永远不会生效（tag 会保持 "default"），这是最容易踩的一个坑。</p>
 */
public class LabObjectFactory extends DefaultObjectFactory {

    private static final AtomicInteger CREATE_COUNT = new AtomicInteger();

    private String tag = "default";

    /** 知识点：XML 里的 {@code <property>} 通过这里注入；DefaultObjectFactory 默认不处理。 */
    @Override
    public void setProperties(Properties properties) {
        this.tag = properties.getProperty("tag", "default");
    }

    public String getTag() {
        return tag;
    }

    @Override
    public <T> T create(Class<T> type) {
        CREATE_COUNT.incrementAndGet();
        return super.create(type);
    }

    @Override
    public <T> T create(Class<T> type, List<Class<?>> constructorArgTypes, List<Object> constructorArgs) {
        CREATE_COUNT.incrementAndGet();
        return super.create(type, constructorArgTypes, constructorArgs);
    }

    public static int createCount() {
        return CREATE_COUNT.get();
    }

    public static void reset() {
        CREATE_COUNT.set(0);
    }
}
