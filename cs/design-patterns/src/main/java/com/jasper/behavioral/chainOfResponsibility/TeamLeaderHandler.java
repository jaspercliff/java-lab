package com.jasper.behavioral.chainOfResponsibility;

import lombok.extern.slf4j.Slf4j;

/** 组长：审批 3 天以内的请假 */
@Slf4j
public class TeamLeaderHandler extends LeaveHandler {

    @Override
    protected boolean canApprove(LeaveRequest request) {
        return request.days() <= 3;
    }

    @Override
    protected void approve(LeaveRequest request) {
        log.info("组长审批通过: {}", request);
    }
}
