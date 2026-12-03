package com.jasper.creational.simpleFactory;

/**
 * @author jasper
 * @since 2026-12-03 <br/>
 */
public final class EmailNotifier implements Notifier {

    @Override
    public void send(final String message) {
        System.out.println("邮件发送：" + message);
    }
}

