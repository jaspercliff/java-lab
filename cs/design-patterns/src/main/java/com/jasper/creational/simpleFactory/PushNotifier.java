package com.jasper.creational.simpleFactory;

/**
 * @author jasper
 * @since 2026-12-03 <br/>
 */
public final class PushNotifier implements Notifier {

    @Override
    public void send(final String message) {
        System.out.println("App 推送：" + message);
    }
}

