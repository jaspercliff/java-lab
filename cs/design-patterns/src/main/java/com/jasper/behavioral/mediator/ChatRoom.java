package com.jasper.behavioral.mediator;

import java.util.ArrayList;
import java.util.List;

/**
 * 具体中介者：聊天室，负责把消息转发给其他用户。
 */
public class ChatRoom implements Mediator {

    private final List<User> users = new ArrayList<>();

    public void addUser(User user) {
        users.add(user);
    }

    @Override
    public void sendMessage(String message, User sender) {
        // 消息广播给除发送者以外的所有用户
        for (User user : users) {
            if (user != sender) {
                user.receive(message, sender);
            }
        }
    }
}
