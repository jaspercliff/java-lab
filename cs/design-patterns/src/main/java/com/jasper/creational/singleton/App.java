package com.jasper.creational.singleton;

/**
 * @author jasper
 * @since 2026-12-01 22:24:56 <br>
 */
public class App {
    public static void main(String[] args) {
        EagerSingle.getInstance();
        LazySingle.getInstance();
        DoubleCheckSingle.getInstance();
        StaticInnerClassSingleton.getInstance();
        Singleton.INSTANCE.execute();
    }
}
