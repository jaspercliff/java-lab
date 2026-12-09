package com.jasper.behavioral.chainOfResponsibility;

/**
 * 请假请求：沿责任链传递的请求对象。
 *
 * @param name 请假人
 * @param days 请假天数
 */
public record LeaveRequest(String name, int days) {
}
