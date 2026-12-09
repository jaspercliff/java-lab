package com.jasper.behavioral.iterator;

import java.util.ArrayList;
import java.util.List;

/**
 * 书架：聚合对象，提供迭代器但不暴露内部存储结构。
 */
public class BookShelf {

    private final List<Book> books = new ArrayList<>();

    public void addBook(Book book) {
        books.add(book);
    }

    public Book getBookAt(int index) {
        return books.get(index);
    }

    public int size() {
        return books.size();
    }

    /**
     * 返回自定义迭代器，客户端只依赖 {@link Iterator} 接口遍历。
     */
    public Iterator<Book> iterator() {
        return new BookShelfIterator(this);
    }
}
