package com.jasper.structural.proxy.dynamic.jdk;

import com.jasper.monitor.TimeTracker;
import lombok.RequiredArgsConstructor;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;

@RequiredArgsConstructor
public class WatchInvocationHandler implements InvocationHandler {

    private final Object target;

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        String phone = (String) args[0];

        // 统一动态代理的权限拦截行为，避免 110 号码仍继续调用真实短信服务。
        if ("110".equals(phone)) {
            throw new IllegalArgumentException("phone number is not allowed");
        }

        return TimeTracker.measure(
                "sms-jdk-proxy",
                () -> method.invoke(target, args));
    }
}
