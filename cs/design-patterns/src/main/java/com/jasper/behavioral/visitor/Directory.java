package com.jasper.behavioral.visitor;

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;

/** 目录：组合节点，可以包含文件和其他目录 */
@Getter
public class Directory implements FileSystemNode {

    private final String name;
    private final List<FileSystemNode> children = new ArrayList<>();

    public Directory(String name) {
        this.name = name;
    }

    public void add(FileSystemNode node) {
        children.add(node);
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
        // 遍历子节点，把访问请求派发下去
        for (FileSystemNode child : children) {
            child.accept(visitor);
        }
    }
}
