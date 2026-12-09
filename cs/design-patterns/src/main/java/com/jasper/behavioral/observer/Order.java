package com.jasper.behavioral.observer;

import java.util.ArrayList;
import java.util.List;

/**
 * 具体主题：订单。状态变化时通知所有已登记的观察者。
 */
public class Order {

    private final String orderId;
    private OrderStatus status;
    private final List<OrderObserver> observers = new ArrayList<>();

    public Order(String orderId) {
        this.orderId = orderId;
        this.status = OrderStatus.CREATED;
    }

    public void addObserver(OrderObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(OrderObserver observer) {
        observers.remove(observer);
    }

    /** 订单状态变化，通知所有观察者 */
    public void changeStatus(OrderStatus newStatus) {
        OrderStatus oldStatus = this.status;
        this.status = newStatus;
        for (OrderObserver observer : observers) {
            observer.onOrderStatusChanged(this, oldStatus, newStatus);
        }
    }

    public String getOrderId() {
        return orderId;
    }

    public OrderStatus getStatus() {
        return status;
    }
}
