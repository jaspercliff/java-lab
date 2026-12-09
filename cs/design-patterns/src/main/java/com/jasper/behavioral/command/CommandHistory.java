package com.jasper.behavioral.command;

import java.util.ArrayDeque;
import java.util.Deque;

/** 命令调用者：持有命令历史栈，支持撤销 queue offer poll stack push pop */
public class CommandHistory {

    private final Deque<Command> history = new ArrayDeque<>();

    public void execute(Command command) {
        command.execute();
        // 队首
        history.push(command);
    }

    public void undo() {
        // 队首
        Command command = history.poll();
        if (command != null) {
            command.undo();
        }
    }
}
