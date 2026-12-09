package com.jasper.behavioral.command;

public class CommandDemo {

    public static void main(String[] args) {
        TextEditor editor = new TextEditor();
        CommandHistory history = new CommandHistory();

        // 文本编辑器输入 Hello，然后在 index=5 处插入空格 + World
        editor.insert(0, "Hello");
        System.out.println("初始文本: " + editor.getText());

        history.execute(new InsertCommand(editor, 5, " World"));
        System.out.println("插入后: " + editor.getText());

        // 撤销最后一次插入，回到 Hello
        history.undo();
        System.out.println("撤销后: " + editor.getText());

        // 执行删除命令：删除 index=1 长度为 3 的字符（ell）
        history.execute(new DeleteCommand(editor, 1, 3));
        System.out.println("删除后: " + editor.getText());

        // 撤销删除，恢复 Hello
        history.undo();
        System.out.println("再撤销: " + editor.getText());
    }
}
