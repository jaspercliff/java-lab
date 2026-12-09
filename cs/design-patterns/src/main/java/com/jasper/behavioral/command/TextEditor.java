package com.jasper.behavioral.command;

/** 命令接收者：真正执行业务操作的对象 */
public class TextEditor {

    private final StringBuilder text = new StringBuilder();

    public void insert(int index, String content) {
        text.insert(index, content);
    }

    public void delete(int index, int length) {
        text.delete(index, index + length);
    }

    public String getText() {
        return text.toString();
    }
}
