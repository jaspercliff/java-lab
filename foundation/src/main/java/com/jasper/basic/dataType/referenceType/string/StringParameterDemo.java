package com.jasper.basic.dataType.referenceType.string;

/**
 * @author jasper
 * @since 2026-12-13 <br>
 */
public class StringParameterDemo {
    public static void main(String[] args) {
        String value = "Hello";
        changeReference(value);

        // 方法只改变了局部参数的引用，原变量仍指向 "Hello"
        System.out.println(value); // Hello
    }

    private static void changeReference(String str) {
        str = "World";
        System.out.println(str); // World
    }
}
