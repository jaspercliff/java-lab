package com.jasper.behavioral.visitor;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** 文件：叶子节点 */
@AllArgsConstructor
@Getter
public class File implements FileSystemNode {

    private final String name;
    private final long size;

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }
}
