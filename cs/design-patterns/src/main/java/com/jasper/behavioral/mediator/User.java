package com.jasper.behavioral.mediator;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** 同事对象：用户之间不直接通信，只通过中介者交互。 */
@AllArgsConstructor
@Getter
public class User {

    private final String name;
    private final Mediator mediator;

    public void send(String message) {
        System.out.println(name + " 发送消息：" + message);
        mediator.sendMessage(message, this);
    }

    public void receive(String message, User sender) {
        System.out.println(name + " 收到 " + sender.getName() + " 的消息：" + message);
    }
}
