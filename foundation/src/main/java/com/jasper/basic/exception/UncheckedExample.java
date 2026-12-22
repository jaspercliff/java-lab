package com.jasper.basic.exception;

/**
 * @author jasper
 * @since 2026-12-22 <br>
 */
public class UncheckedExample {
    public static int parsePositive(String text) {
        int value = Integer.parseInt(text);
        if (value <= 0) {
            throw new IllegalArgumentException("value 必须大于 0");
        }
        return value;
    }

    public static void main(String[] args) {
        System.out.println(parsePositive("10"));

        // System.out.println(parsePositive("-10"));
        System.out.println(parsePositive("abc")); // NumberFormatException
    }
}
