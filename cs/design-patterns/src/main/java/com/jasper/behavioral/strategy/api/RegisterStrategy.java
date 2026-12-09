package com.jasper.behavioral.strategy.api;

import com.jasper.behavioral.strategy.model.RegisterContext;
import com.jasper.behavioral.strategy.model.RegisterResult;
import com.jasper.behavioral.strategy.model.RegisterType;

public interface RegisterStrategy {

    RegisterType getRegisterType();

    RegisterResult doRegister(RegisterContext context);
}
