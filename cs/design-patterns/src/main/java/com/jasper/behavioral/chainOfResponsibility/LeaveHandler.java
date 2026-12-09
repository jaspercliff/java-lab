package com.jasper.behavioral.chainOfResponsibility;

import lombok.extern.slf4j.Slf4j;

/**
 * 责任链模式：请假审批示例
 * <p>
 * 抽象处理者：定义处理接口，并持有下一个处理者的引用。
 */
@Slf4j
public abstract class LeaveHandler {

    private LeaveHandler next;

    public void setNext(LeaveHandler next) {
        this.next = next;
    }

    public void handle(LeaveRequest request) {
        if (canApprove(request)) {
            approve(request);
        } else if (next != null) {
            next.handle(request);
        } else {
            log.warn("无人能审批: {}", request);
        }
    }

    protected abstract boolean canApprove(LeaveRequest request);

    protected abstract void approve(LeaveRequest request);
}
