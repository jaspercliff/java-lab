package com.jasper.structural.bridge;

public class BridgeDemo {
    public static void main(String[] args) {
        MessageSender email = new EmailSender();
        MessageSender sms = new SmsSender();

        Notification urgentEmail = new UrgentNotification(email);
        Notification normalSms = new NormalNotification(sms);

        urgentEmail.notify("系统奔溃!");
        normalSms.notify("账户登录");
    }
}
