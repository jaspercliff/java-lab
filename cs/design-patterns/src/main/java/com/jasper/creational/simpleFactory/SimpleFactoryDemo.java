package com.jasper.creational.simpleFactory;

/**
 * @author jasper
 * @since 2026-12-03 <br/>
 */
public final class SimpleFactoryDemo {

    private SimpleFactoryDemo() {
    }

    public static void main(final String[] args) {
        final Notifier sms = NotificationFactory.create("sms");
        sms.send("验证码 123456");

        final Notifier email = NotificationFactory.create("email");
        email.send("账单已生成");

        // 未知渠道直接失败，而不是返回一个 null 让调用方自己踩坑
        try {
            NotificationFactory.create("fax");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
}

