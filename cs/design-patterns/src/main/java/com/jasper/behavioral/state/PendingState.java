package com.jasper.behavioral.state;

/**
 * 待支付状态：调用 handle 后进入已支付状态。
 */
public class PendingState implements OrderState {

    @Override
    public void handle(OrderContext context) {
        System.out.println("订单待支付，用户完成支付");
        context.setState(new PaidState());
    }
}
