package com.jasper.structural.proxy.dynamic.cglib;

import net.sf.cglib.proxy.Enhancer;

public class MainDemo {

    public static void main(String[] args) {
        Enhancer enhancer = new Enhancer();
        enhancer.setSuperclass(AwsSmsService.class);
        enhancer.setCallback(new WatchInterceptor());

        AwsSmsService proxy = (AwsSmsService) enhancer.create();

        System.out.println(proxy.send("110", "hello"));
        System.out.println(proxy.send("120", "world"));
    }
}
