package com.jasper.behavioral.strategy.impl;

import com.jasper.behavioral.strategy.api.RegisterStrategy;
import com.jasper.behavioral.strategy.model.RegisterContext;
import com.jasper.behavioral.strategy.model.RegisterResult;
import com.jasper.behavioral.strategy.model.RegisterType;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class MobileStrategy implements RegisterStrategy {

    @Override
    public RegisterType getRegisterType() {
        return RegisterType.MOBILE;
    }

    @Override
    public RegisterResult doRegister(RegisterContext context) {
        log.info("手机号注册: username={}", context.username());
        return new RegisterResult(RegisterType.MOBILE, context.username(), "手机号注册成功");
    }
}
