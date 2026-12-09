package com.jasper.behavioral.chainOfResponsibility;

public class ChainOfResponsibilityDemo {

    public static void main(String[] args) {
        // 构建责任链：组长 -> 经理 -> 总监
        LeaveHandler teamLeader = new TeamLeaderHandler();
        LeaveHandler manager = new ManagerHandler();
        LeaveHandler director = new DirectorHandler();
        teamLeader.setNext(manager);
        manager.setNext(director);

        // 请求会沿责任链传递，直到有处理者可以审批
        teamLeader.handle(new LeaveRequest("小明", 2));
        teamLeader.handle(new LeaveRequest("小红", 5));
        teamLeader.handle(new LeaveRequest("小刚", 10));
    }
}
