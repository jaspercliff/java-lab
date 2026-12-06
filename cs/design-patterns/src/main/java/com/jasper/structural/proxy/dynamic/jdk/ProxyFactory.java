package com.jasper.structural.proxy.dynamic.jdk;

import java.lang.reflect.Proxy;

public class ProxyFactory {

    @SuppressWarnings("unchecked")
    public static <T> T createProxy(T target) {
        Class<?>[] interfaceTypes = target.getClass().getInterfaces();

        Object proxy =
                Proxy.newProxyInstance(
                        target.getClass().getClassLoader(), interfaceTypes, new WatchInvocationHandler(target));

        return (T) proxy;
    }
}
