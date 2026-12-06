package com.jasper.structural.proxy.dynamic.cglib;

import com.jasper.monitor.TimeTracker;
import com.jasper.structural.proxy.SmsResponse;
import lombok.extern.slf4j.Slf4j;
import net.sf.cglib.proxy.MethodInterceptor;
import net.sf.cglib.proxy.MethodProxy;

import java.lang.reflect.Method;

@Slf4j
public class WatchInterceptor implements MethodInterceptor {

    @Override
    public Object intercept(Object target, Method method, Object[] args, MethodProxy methodProxy)
            throws Throwable {
        String phone = (String) args[0];

        if ("110".equals(phone)) {
            // 不再调用目标方法，保护代理统一拒绝禁止号码。
            log.info("sensitive phone number is not allowed");
            return new SmsResponse("REJECTED");
        }

        try (TimeTracker tracker = TimeTracker.start("sms-cglib-proxy")) {
            return methodProxy.invokeSuper(target, args);
        } catch (Throwable throwable) {
            // CGLIB 的 invokeSuper 会抛出 Throwable；标记失败后保持原异常继续透传。
            throw throwable;
        }
    }
}
