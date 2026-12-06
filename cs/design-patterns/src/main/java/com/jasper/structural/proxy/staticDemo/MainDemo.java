package com.jasper.structural.proxy.staticDemo;

import com.jasper.structural.proxy.SmsService;

/** 静态代理演示：代理对象和真实对象实现同一个 {@link SmsService} 接口， 调用方无需改动依赖，即可在调用前后插入增强逻辑（此处为耗时统计）。 */
public class MainDemo {
    public static void main(String[] args) {
        SmsService realService = new AliSmsService();
        SmsService proxy = new SmsServiceProxy(realService);

        System.out.println("--- 直接调用真实对象 ---");
        System.out.println(realService.send("110", "hello"));

        System.out.println("--- 通过静态代理调用 ---");
        System.out.println(proxy.send("120", "world"));

        try {
            proxy.send("110", "world");
        } catch (IllegalArgumentException exception) {
            System.out.println(exception.getMessage());
        }
    }
}
