package com.jasper.behavioral.observer;

import lombok.extern.slf4j.Slf4j;

/** 具体观察者：订单支付成功后发放优惠券 */
@Slf4j
public class CouponIssuer implements OrderObserver {

    @Override
    public void onOrderStatusChanged(Order order, OrderStatus oldStatus, OrderStatus newStatus) {
        if (newStatus == OrderStatus.PAID) {
            log.info("[优惠券] 订单 {} 已支付, 发放优惠券", order.getOrderId());
        }
    }
}
