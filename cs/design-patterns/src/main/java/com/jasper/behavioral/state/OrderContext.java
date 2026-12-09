package com.jasper.behavioral.state;

/**
 * 上下文：持有当前状态，并把状态流转委托给状态对象。
 */
public class OrderContext {

    private OrderState currentState;

    public OrderContext() {
        // 初始状态：待支付
        this.currentState = new PendingState();
    }

    public void setState(OrderState state) {
        this.currentState = state;
    }

    /**
     * 触发当前状态的处理逻辑，状态对象内部完成状态切换。
     */
    public void proceed() {
        currentState.handle(this);
    }
}
