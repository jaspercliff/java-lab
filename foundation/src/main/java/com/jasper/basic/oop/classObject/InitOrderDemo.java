package com.jasper.basic.oop.classObject;

/**
 * @author jasper
 * @since 2026-12-22 <br>
 */
public class InitOrderDemo {
    private int value = 10;

    // 实例初始化块
    {
        value = 20;
        System.out.println("instance block");
    }

    public InitOrderDemo() {
        System.out.println("constructor, value = " + value);
    }

    public static void main(String[] args) {
        new InitOrderDemo();
    }
}
