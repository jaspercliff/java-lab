package com.jasper.behavioral.iterator;

/**
 * 迭代器模式：书架遍历示例
 * <p>
 * 抽象迭代器：定义遍历接口。
 */
public interface Iterator<T> {

    boolean hasNext();

    T next();
}
