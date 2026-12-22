package com.jasper.basic.oop.staticDemo;

/**
 * @author jasper
 * @since 2026-12-22 <br>
 */
public class StaticBlockDemo {
    private static final int BASE;
    private static final int DOUBLE_BASE;

    static {
        System.out.println("静态代码块执行");
        BASE = 10;
        DOUBLE_BASE = BASE * 2;
    }

    public static void main(String[] args) {
        System.out.println(BASE); // 10
        System.out.println(DOUBLE_BASE); // 20
        System.out.println("main 方法执行");
    }
}
