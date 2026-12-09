package com.jasper.behavioral.visitor;

/** 具体访问者：统计整个文件系统的总大小 */
public class SizeCalculator implements Visitor {

    private long totalSize;

    @Override
    public void visit(File file) {
        totalSize += file.getSize();
    }

    @Override
    public void visit(Directory directory) {
        // 目录本身不占大小，大小由子文件累加
    }

    public long getTotalSize() {
        return totalSize;
    }
}
