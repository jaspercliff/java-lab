package com.jasper.behavioral.memento;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 备忘录模式：文本编辑器回滚示例
 *
 * <p>备忘录：保存发起人的内部状态快照。
 */
@AllArgsConstructor
@Getter
public class Memento {

    private final String text;
}
