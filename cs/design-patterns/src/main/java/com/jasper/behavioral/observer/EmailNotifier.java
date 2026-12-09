package com.jasper.behavioral.observer;

import lombok.extern.slf4j.Slf4j;

/** 具体观察者：订单状态变化时发送邮件通知用户 */
@Slf4j
public class EmailNotifier implements OrderObserver {

    @Override
    public void onOrderStatusChanged(Order order, OrderStatus oldStatus, OrderStatus newStatus) {
        log.info("[邮件] 订单 {} 状态变化: {} -> {}, 发送邮件", order.getOrderId(), oldStatus, newStatus);
    }
}
