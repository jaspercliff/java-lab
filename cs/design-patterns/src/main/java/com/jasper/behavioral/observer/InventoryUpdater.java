package com.jasper.behavioral.observer;

import lombok.extern.slf4j.Slf4j;

/** 具体观察者：订单支付成功后扣减库存 */
@Slf4j
public class InventoryUpdater implements OrderObserver {

    @Override
    public void onOrderStatusChanged(Order order, OrderStatus oldStatus, OrderStatus newStatus) {
        if (newStatus == OrderStatus.PAID) {
            log.info("[库存] 订单 {} 已支付, 扣减库存", order.getOrderId());
        }
    }
}
