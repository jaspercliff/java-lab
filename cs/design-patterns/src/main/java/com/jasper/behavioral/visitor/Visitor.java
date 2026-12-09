package com.jasper.behavioral.visitor;

/**
 * 访问者模式：文件系统统计示例
 * <p>
 * 抽象访问者：为每种元素类型定义一个 visit 方法。
 */
public interface Visitor {

    void visit(File file);

    void visit(Directory directory);
}
