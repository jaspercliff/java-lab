package com.jasper.behavioral.chainOfResponsibility;

import lombok.extern.slf4j.Slf4j;

/** 总监：审批 7 天以上的请假 */
@Slf4j
public class DirectorHandler extends LeaveHandler {

    @Override
    protected boolean canApprove(LeaveRequest request) {
        return request.days() > 7;
    }

    @Override
    protected void approve(LeaveRequest request) {
        log.info("总监审批通过: {}", request);
    }
}
