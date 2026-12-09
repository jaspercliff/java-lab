package com.jasper.behavioral.command;

/** 具体命令：删除指定区间的文本，undo 时把删掉的内容插回去 */
public class DeleteCommand implements Command {

    private final TextEditor editor;
    private final int index;
    private final int length;
    private String deletedContent;

    public DeleteCommand(TextEditor editor, int index, int length) {
        this.editor = editor;
        this.index = index;
        this.length = length;
    }

    @Override
    public void execute() {
        // 先记录被删除的内容，undo 时才能恢复
        deletedContent = editor.getText().substring(index, index + length);
        editor.delete(index, length);
    }

    @Override
    public void undo() {
        editor.insert(index, deletedContent);
    }
}
