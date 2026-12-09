package com.jasper.behavioral.chainOfResponsibility;

import lombok.extern.slf4j.Slf4j;

/** 经理：审批 3~7 天以内的请假 */
@Slf4j
public class ManagerHandler extends LeaveHandler {

    @Override
    protected boolean canApprove(LeaveRequest request) {
        return request.days() <= 7;
    }

    @Override
    protected void approve(LeaveRequest request) {
        log.info("经理审批通过: {}", request);
    }
}
