package com.jasper.creational.simpleFactory;

/**
 * @author jasper
 * @since 2026-12-03 <br/>
 */
public final class SmsNotifier implements Notifier {

    @Override
    public void send(final String message) {
        System.out.println("短信发送：" + message);
    }
}

