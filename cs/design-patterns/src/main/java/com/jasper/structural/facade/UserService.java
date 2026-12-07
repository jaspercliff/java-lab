package com.jasper.structural.facade;

public class UserService {
    public void resetPassword(String userId) {
        System.out.println("重置密码：用户 " + userId);
    }

    public void logActivity(String userId) {
        System.out.println("记录活动日志：用户 " + userId);
    }
}
