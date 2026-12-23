package com.jasper.basic.generics;

import java.util.List;

/**
 * @author jasper
 * @since 2026-12-23 <br>
 */
public class MaxUtils {
    public static <T extends Comparable<T>> T max(List<T> values) {
        if (values.isEmpty()) {
            throw new IllegalArgumentException("values 不能为空");
        }
        T result = values.get(0);
        for (int i = 1; i < values.size(); i++) {
            T current = values.get(i);
            if (current.compareTo(result) > 0) {
                result = current;
            }
        }
        return result;
    }

    public static void main(String[] args) {
        System.out.println(max(List.of(3, 8, 2))); // 8
        System.out.println(max(List.of("a", "c", "b"))); // c
    }
}
