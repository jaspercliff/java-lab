package com.jasper.behavioral.memento;

/**
 * 发起人：需要被保存和恢复状态的对象。
 */
public class TextEditor {

    private String text;

    public void write(String text) {
        this.text = text;
    }

    public String getText() {
        return text;
    }

    /**
     * 创建当前状态的备忘录。
     */
    public Memento createMemento() {
        return new Memento(text);
    }

    /**
     * 从备忘录恢复状态。
     */
    public void restore(Memento memento) {
        this.text = memento.getText();
    }
}
