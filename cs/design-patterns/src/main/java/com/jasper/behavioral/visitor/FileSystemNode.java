package com.jasper.behavioral.visitor;

/** 元素接口：接受访问者 */
public interface FileSystemNode {

    void accept(Visitor visitor);
}
