package com.jasper.behavioral.strategy.impl;

import com.jasper.behavioral.strategy.api.RegisterStrategy;
import com.jasper.behavioral.strategy.model.RegisterContext;
import com.jasper.behavioral.strategy.model.RegisterResult;
import com.jasper.behavioral.strategy.model.RegisterType;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class EmailStrategy implements RegisterStrategy {

    @Override
    public RegisterType getRegisterType() {
        return RegisterType.EMAIL;
    }

    @Override
    public RegisterResult doRegister(RegisterContext context) {
        log.info("邮箱注册: username={}", context.username());
        return new RegisterResult(RegisterType.EMAIL, context.username(), "邮箱注册成功");
    }
}
