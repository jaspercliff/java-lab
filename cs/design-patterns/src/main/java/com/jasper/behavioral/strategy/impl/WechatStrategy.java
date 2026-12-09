package com.jasper.behavioral.strategy.impl;

import com.jasper.behavioral.strategy.api.RegisterStrategy;
import com.jasper.behavioral.strategy.model.RegisterContext;
import com.jasper.behavioral.strategy.model.RegisterResult;
import com.jasper.behavioral.strategy.model.RegisterType;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class WechatStrategy implements RegisterStrategy {

    @Override
    public RegisterType getRegisterType() {
        return RegisterType.WECHAT;
    }

    @Override
    public RegisterResult doRegister(RegisterContext context) {
        log.info("微信授权注册: username={}", context.username());
        return new RegisterResult(RegisterType.WECHAT, context.username(), "微信注册成功");
    }
}
