package com.jasper.behavioral.observer;

/**
 * 观察者模式：订单状态变更通知示例
 * <p>
 * 抽象观察者：订单状态变化时，各观察者收到通知并做出响应。
 */
public interface OrderObserver {

    void onOrderStatusChanged(Order order, OrderStatus oldStatus, OrderStatus newStatus);
}
