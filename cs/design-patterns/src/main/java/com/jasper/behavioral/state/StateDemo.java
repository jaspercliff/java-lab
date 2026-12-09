package com.jasper.behavioral.state;

public class StateDemo {

    public static void main(String[] args) {
        OrderContext order = new OrderContext();

        // 依次触发状态流转：待支付 -> 已支付 -> 已发货 -> 已完成
        order.proceed();
        order.proceed();
        order.proceed();
        order.proceed();
    }
}
