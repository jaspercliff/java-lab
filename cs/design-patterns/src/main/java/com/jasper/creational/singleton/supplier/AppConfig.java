package com.jasper.creational.singleton.supplier;

/**
 * @author jasper
 * @since 2026-12-01 <br>
 */
public class AppConfig {

    private AppConfig() {}

    private static final SingletonHolder<AppConfig> HOLDER = new SingletonHolder<>(AppConfig::new);

    public static AppConfig getInstance() {
        return HOLDER.get();
    }
}
