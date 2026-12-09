package com.jasper.behavioral.memento;

import java.util.ArrayDeque;
import java.util.Deque;

/** 负责人：管理备忘录的历史记录，不接触发起人的内部状态。 stack push pop */
public class History {

    private final Deque<Memento> history = new ArrayDeque<>();

    public void save(Memento memento) {
        history.push(memento);
    }

    public Memento undo() {
        // 弹出当前状态后，栈顶即为上一次保存的状态
        history.pop();
        return history.peek();
    }

    public boolean hasHistory() {
        return !history.isEmpty();
    }
}
