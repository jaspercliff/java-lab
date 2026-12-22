package com.jasper.basic.oop.staticDemo;

/**
 * @author jasper
 * @since 2026-12-22 <br>
 */
class ChildInitDemo extends ParentInitDemo {
    static {
        System.out.println("2. 子类静态代码块");
    }

    ChildInitDemo() {
        super();
        System.out.println("4. 子类构造方法");
    }

    public static void main(String[] args) {
        new ChildInitDemo();
        System.out.println("--- 第二次创建对象 ---");
        new ChildInitDemo();
    }
}
