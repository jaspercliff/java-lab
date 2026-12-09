package com.jasper.behavioral.observer;

import lombok.extern.slf4j.Slf4j;

/** 具体观察者：订单状态变化时发送短信通知用户 */
@Slf4j
public class SmsNotifier implements OrderObserver {

    @Override
    public void onOrderStatusChanged(Order order, OrderStatus oldStatus, OrderStatus newStatus) {
        log.info("[短信] 订单 {} 状态变化: {} -> {}, 通知用户", order.getOrderId(), oldStatus, newStatus);
    }
}
