package com.jasper.basic.oop.classObject;

/**
 * @author jasper
 * @since 2026-12-22 <br>
 */
public class Book {
    private final String title;

    private final String author;

    public Book(String title) {
        // 通过 this(...) 在一个构造方法中调用另一个构造方法
        // this(...) 必须位于构造方法的第一条语句，用于复用初始化逻辑
        this(title, "Unknown");
    }

    public Book(String title, String author) {
        this.title = title;
        this.author = author;
    }
}
