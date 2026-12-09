package com.jasper.behavioral.state;

/**
 * 已完成状态：终态，不切换到其他状态。
 */
public class CompletedState implements OrderState {

    @Override
    public void handle(OrderContext context) {
        System.out.println("订单已完成，流程结束");
    }
}
