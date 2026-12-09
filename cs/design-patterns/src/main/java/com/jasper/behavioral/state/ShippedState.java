package com.jasper.behavioral.state;

/**
 * 已发货状态：调用 handle 后进入已完成状态。
 */
public class ShippedState implements OrderState {

    @Override
    public void handle(OrderContext context) {
        System.out.println("订单已发货，等待确认收货");
        context.setState(new CompletedState());
    }
}
