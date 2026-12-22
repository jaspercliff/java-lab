package com.jasper.basic.oop.staticDemo;

/**
 * @author jasper
 * @since 2026-12-22 <br>
 */
public class StaticOrderDemo {
    private static int first = initFirst();
    private static int second = 20;

    static {
        System.out.println("first = " + first + ", second = " + second);
    }

    private static int initFirst() {
        System.out.println("initFirst");
        return 10;
    }

    public static void main(String[] args) {
        // 先输出 initFirst，再输出 first = 10, second = 20
    }
}
