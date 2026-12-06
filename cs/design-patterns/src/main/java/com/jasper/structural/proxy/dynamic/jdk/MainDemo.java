package com.jasper.structural.proxy.dynamic.jdk;

import com.jasper.structural.proxy.SmsService;

public class MainDemo {
    public static void main(String[] args) {
        SmsService target = new TxSmsService();
        SmsService proxy = (SmsService) ProxyFactory.createProxy(target);

        System.out.println(proxy.send("120", "text message"));

        try {
            proxy.send("110", "text message");
        } catch (IllegalArgumentException exception) {
            System.out.println(exception.getMessage());
        }
    }
}
