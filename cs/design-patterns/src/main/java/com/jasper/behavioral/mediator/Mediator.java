package com.jasper.behavioral.mediator;

/**
 * 中介者模式：聊天室示例
 * <p>
 * 抽象中介者：定义同事之间通信的接口。
 */
public interface Mediator {

    void sendMessage(String message, User sender);
}
