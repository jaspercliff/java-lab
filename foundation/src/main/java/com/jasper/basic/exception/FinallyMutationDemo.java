package com.jasper.basic.exception;

/**
 * @author jasper
 * @since 2026-12-22 <br>
 */
public class FinallyMutationDemo {
    public static void main(String[] args) {
        StringBuilder builder = new StringBuilder("hello");
        StringBuilder result = build(builder);
        System.out.println(result); // [modified]
    }

    private static StringBuilder build(StringBuilder builder) {
        try {
            return builder;
        } finally {
            builder.setLength(0);
            builder.append("[modified]");
        }
    }
}
