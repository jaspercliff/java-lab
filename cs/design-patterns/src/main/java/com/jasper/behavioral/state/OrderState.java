package com.jasper.behavioral.state;

/**
 * 状态接口：定义在该状态下允许执行的行为。
 */
public interface OrderState {

    /**
     * 处理当前状态下的动作，并负责切换到下一个状态。
     */
    void handle(OrderContext context);
}
