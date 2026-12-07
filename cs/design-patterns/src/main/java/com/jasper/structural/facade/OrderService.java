package com.jasper.structural.facade;

public class OrderService {
    public void createOrder(String userId, String product) {
        System.out.println("创建订单：用户 " + userId + " - 商品 " + product);
    }
}
