package com.jasper.behavioral.command;

/**
 * 命令接口：把请求封装成对象，支持执行与撤销。
 */
public interface Command {

    void execute();

    void undo();
}
