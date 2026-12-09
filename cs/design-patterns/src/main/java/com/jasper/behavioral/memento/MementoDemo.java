package com.jasper.behavioral.memento;

public class MementoDemo {

    public static void main(String[] args) {
        TextEditor editor = new TextEditor();
        History history = new History();

        // 编辑第一版并保存
        editor.write("第一版：你好，世界");
        history.save(editor.createMemento());

        // 编辑第二版并保存
        editor.write("第二版：你好，Java");
        history.save(editor.createMemento());

        // 编辑第三版，但不想保存
        editor.write("第三版：写错了");
        System.out.println("当前内容：" + editor.getText());

        // 撤销一次：撤销最后一次保存的操作，回到上一次保存点
        if (history.hasHistory()) {
            editor.restore(history.undo());
        }
        System.out.println("撤销后内容：" + editor.getText());
    }
}
