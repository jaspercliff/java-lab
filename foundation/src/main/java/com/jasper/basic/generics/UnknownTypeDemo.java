package com.jasper.basic.generics;

import java.util.List;

/**
 * @author jasper
 * @since 2026-12-23 <br>
 */
public class UnknownTypeDemo {
    public static void printAll(List<?> list) {
        for (Object item : list) {
            System.out.println(item);
        }
    }

    public static void main(String[] args) {
        printAll(List.of("a", "b"));
        printAll(List.of(1, 2, 3));
    }
}
