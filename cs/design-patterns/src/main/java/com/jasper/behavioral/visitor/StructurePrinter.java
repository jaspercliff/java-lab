package com.jasper.behavioral.visitor;

import lombok.extern.slf4j.Slf4j;

/** 具体访问者：遍历文件系统并打印目录结构 */
@Slf4j
public class StructurePrinter implements Visitor {

    private final StringBuilder tree = new StringBuilder();

    @Override
    public void visit(File file) {
        tree.append("  ").append(file.getName())
                .append(" (").append(file.getSize()).append(" bytes)\n");
    }

    @Override
    public void visit(Directory directory) {
        tree.append(directory.getName()).append("/\n");
    }

    public String getTree() {
        return tree.toString();
    }
}
