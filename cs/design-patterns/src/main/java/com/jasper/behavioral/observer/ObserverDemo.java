package com.jasper.behavioral.observer;

public class ObserverDemo {

    public static void main(String[] args) {
        Order order = new Order("SO20261208001");
        order.addObserver(new SmsNotifier());
        order.addObserver(new EmailNotifier());
        order.addObserver(new InventoryUpdater());
        order.addObserver(new CouponIssuer());

        // 下单创建，通知用户
        order.changeStatus(OrderStatus.PAID);      // 支付成功：通知 + 扣库存 + 发券
        order.changeStatus(OrderStatus.SHIPPED);   // 已发货：通知用户
        order.changeStatus(OrderStatus.DELIVERED); // 已签收：通知用户
    }
}
