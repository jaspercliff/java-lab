package com.jasper.structural.facade;

public class LogService {
    public void audit(String operation, String detail) {
        System.out.println("审计日志：" + operation + " | " + detail);
    }
}
