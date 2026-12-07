package com.jasper.structural.facade;

public class AccountFacade {
    private final UserService userService;
    private final OrderService orderService;
    private final LogService logService;

    public AccountFacade(UserService userService, OrderService orderService, LogService logService) {
        this.userService = userService;
        this.orderService = orderService;
        this.logService = logService;
    }

    public void resetAccount(String userId) {
        userService.resetPassword(userId);
        userService.logActivity(userId);
        logService.audit("重置账户", "用户 " + userId + " 密码已重置");
    }

    public void placeOrder(String userId, String product) {
        orderService.createOrder(userId, product);
        userService.logActivity(userId);
        logService.audit("下单", "用户 " + userId + " 下单 " + product);
    }
}
