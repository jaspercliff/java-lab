package com.jasper.behavioral.command;

/** 具体命令：在指定位置插入文本，undo 时删除刚插入的文本 */
public class InsertCommand implements Command {

    private final TextEditor editor;
    private final int index;
    private final String content;

    public InsertCommand(TextEditor editor, int index, String content) {
        this.editor = editor;
        this.index = index;
        this.content = content;
    }

    @Override
    public void execute() {
        editor.insert(index, content);
    }

    @Override
    public void undo() {
        editor.delete(index, content.length());
    }
}
