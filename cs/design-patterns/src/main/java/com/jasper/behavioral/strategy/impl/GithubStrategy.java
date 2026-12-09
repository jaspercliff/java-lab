package com.jasper.behavioral.strategy.impl;

import com.jasper.behavioral.strategy.api.RegisterStrategy;
import com.jasper.behavioral.strategy.model.RegisterContext;
import com.jasper.behavioral.strategy.model.RegisterResult;
import com.jasper.behavioral.strategy.model.RegisterType;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class GithubStrategy implements RegisterStrategy {

    @Override
    public RegisterType getRegisterType() {
        return RegisterType.GITHUB;
    }

    @Override
    public RegisterResult doRegister(RegisterContext context) {
        log.info("GitHub 授权注册: username={}", context.username());
        return new RegisterResult(RegisterType.GITHUB, context.username(), "GitHub 注册成功");
    }
}
