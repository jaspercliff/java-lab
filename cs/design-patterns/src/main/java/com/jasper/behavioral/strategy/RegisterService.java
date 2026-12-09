package com.jasper.behavioral.strategy;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.jasper.behavioral.strategy.api.RegisterStrategy;
import com.jasper.behavioral.strategy.model.RegisterContext;
import com.jasper.behavioral.strategy.model.RegisterResult;
import com.jasper.behavioral.strategy.model.RegisterType;

/** 策略上下文：持有策略注册表，按注册方式分发到具体策略。 */
public class RegisterService {

    private final Map<RegisterType, RegisterStrategy> strategyMap;

    public RegisterService(List<RegisterStrategy> strategies) {
        this.strategyMap =
                strategies.stream()
                        .collect(
                                Collectors.toMap(
                                        RegisterStrategy::getRegisterType,
                                        Function.identity(),
                                        (existing, replacement) -> existing, // 冲突处理
                                        () -> new EnumMap<>(RegisterType.class))); // map的实现类型
    }

    public RegisterResult register(RegisterType type, RegisterContext context) {
        RegisterStrategy strategy = strategyMap.get(type);
        if (strategy == null) {
            throw new IllegalArgumentException("暂不支持该注册方式: " + type);
        }
        // 通用前置校验（如 IP 频率限制）与通用后置逻辑（如发送欢迎消息、注册埋点）
        return strategy.doRegister(context);
    }
}
