package com.jasper.structural.proxy.staticDemo;

import com.jasper.monitor.TimeTracker;
import com.jasper.structural.proxy.SmsResponse;
import com.jasper.structural.proxy.SmsService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/** 静态代理：代理类在编译期就已确定，和真实对象实现同一个接口， 调用方通过接口依赖代理类即可，无需感知真实对象。 */
@RequiredArgsConstructor
@Slf4j
public class SmsServiceProxy implements SmsService {
    private final SmsService realService;

    /**
     * 如果某个模块调用时需要代理，则使用该proxy类，不需要则直接使用原对象就好
     *
     * @param phone phone
     * @param message message
     */
    @Override
    public SmsResponse send(String phone, String message) {
        return TimeTracker.measure("sms-static-proxy", () -> {
            if ("110".equals(phone)) {
                // 静态代理统一拦截禁止号码，避免绕过代理直接执行真实短信服务。
                throw new IllegalArgumentException("phone number is not allowed");
            }

            return realService.send(phone, message);
        });
    }
}
