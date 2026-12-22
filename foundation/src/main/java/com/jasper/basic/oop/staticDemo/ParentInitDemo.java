package com.jasper.basic.oop.staticDemo;

/**
 * @author jasper
 * @since 2026-12-22 <br>
 */
class ParentInitDemo {
    static {
        System.out.println("1. 父类静态代码块");
    }

    ParentInitDemo() {
        System.out.println("3. 父类构造方法");
    }
}
