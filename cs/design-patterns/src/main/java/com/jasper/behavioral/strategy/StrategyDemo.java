package com.jasper.behavioral.strategy;

import java.util.List;

import com.jasper.behavioral.strategy.impl.EmailStrategy;
import com.jasper.behavioral.strategy.impl.GithubStrategy;
import com.jasper.behavioral.strategy.impl.MobileStrategy;
import com.jasper.behavioral.strategy.impl.WechatStrategy;
import com.jasper.behavioral.strategy.model.RegisterContext;
import com.jasper.behavioral.strategy.model.RegisterType;

public class StrategyDemo {

    public static void main(String[] args) {
        // 把全部策略注册进上下文，运行时可按注册方式分发
        RegisterService registerService = new RegisterService(
                List.of(
                        new MobileStrategy(),
                        new EmailStrategy(),
                        new GithubStrategy(),
                        new WechatStrategy()));

        // 不同注册方式命中不同策略，客户端只依赖 RegisterService
        System.out.println(registerService.register(
                RegisterType.MOBILE, new RegisterContext("U001", "张三", "123456", RegisterType.MOBILE)));
        System.out.println(registerService.register(
                RegisterType.EMAIL, new RegisterContext("U002", "李四", "123456", RegisterType.EMAIL)));
        System.out.println(registerService.register(
                RegisterType.GITHUB, new RegisterContext("U003", "王五", "123456", RegisterType.GITHUB)));
    }
}
