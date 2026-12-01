package com.jasper.creational.singleton;

/** 懒汉式 使用到的时候才会初始化 会有多线程并发问题 */
public class LazySingle {
    private static LazySingle instance;

    private LazySingle() {}

    public static LazySingle getInstance() {
        // 第一次使用时才创建对象。
        // 线程不安全 可能创建多个对象
        if (instance == null) {
            instance = new LazySingle();
        }
        return instance;
    }
}
