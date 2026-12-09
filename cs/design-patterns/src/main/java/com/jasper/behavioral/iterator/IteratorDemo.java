package com.jasper.behavioral.iterator;

public class IteratorDemo {

    public static void main(String[] args) {
        BookShelf bookShelf = new BookShelf();
        bookShelf.addBook(new Book("设计模式"));
        bookShelf.addBook(new Book("重构"));
        bookShelf.addBook(new Book("代码整洁之道"));

        // 客户端通过迭代器遍历，不关心书架内部的存储结构
        Iterator<Book> iterator = bookShelf.iterator();
        while (iterator.hasNext()) {
            System.out.println("阅读《" + iterator.next().getName() + "》");
        }
    }
}
