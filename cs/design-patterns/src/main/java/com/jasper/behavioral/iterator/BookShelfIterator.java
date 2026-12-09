package com.jasper.behavioral.iterator;

/**
 * 书架迭代器：负责按顺序遍历书架中的书。
 */
public class BookShelfIterator implements Iterator<Book> {

    private final BookShelf bookShelf;
    private int index;

    public BookShelfIterator(BookShelf bookShelf) {
        this.bookShelf = bookShelf;
    }

    @Override
    public boolean hasNext() {
        return index < bookShelf.size();
    }

    @Override
    public Book next() {
        return bookShelf.getBookAt(index++);
    }
}
