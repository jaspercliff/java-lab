package com.jasper.behavioral.state;

/**
 * 已支付状态：调用 handle 后进入已发货状态。
 */
public class PaidState implements OrderState {

    @Override
    public void handle(OrderContext context) {
        System.out.println("订单已支付，商家发货");
        context.setState(new ShippedState());
    }
}
