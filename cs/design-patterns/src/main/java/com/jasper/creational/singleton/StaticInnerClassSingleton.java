package com.jasper.creational.singleton;

/**
 * @author jasper
 * @since 2026-12-01 <br>
 *     利用 JVM 的类初始化机制，实现延迟加载和线程安全
 */
public class StaticInnerClassSingleton {

    private StaticInnerClassSingleton() {}

    // 外部类 StaticInnerClassSingleton 被加载时，内部类 Holder 不一定立即初始化
    // 只有调用Singleton.getInstance(); 才会出发 Holder.INSTANCE 进而初始化 Holder 类，创建 Singleton 实例。
    private static class Holder {
        private static final StaticInnerClassSingleton INSTANCE = new StaticInnerClassSingleton();
    }

    // 调用静态方法会触发初始化
    public static StaticInnerClassSingleton getInstance() {
        return Holder.INSTANCE;
    }
}
