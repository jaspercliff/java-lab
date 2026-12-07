package com.jasper.structural.facade;

public class FacadeDemo {
    public static void main(String[] args) {
        AccountFacade facade = new AccountFacade(
                new UserService(),
                new OrderService(),
                new LogService()
        );

        facade.resetAccount("U001");
        facade.placeOrder("U002", "iPhone 15");
    }
}
