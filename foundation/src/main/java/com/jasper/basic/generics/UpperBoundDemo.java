package com.jasper.basic.generics;

import java.util.List;

/**
 * @author jasper
 * @since 2026-12-23 <br/>
 */
public class UpperBoundDemo {
    public static double sum(List<? extends Number> numbers) {
        double total = 0;
        for (Number number : numbers) {
            total += number.doubleValue();
        }
        return total;
    }

    public static void main(String[] args) {
        System.out.println(sum(List.of(1, 2, 3)));       // 6.0
        System.out.println(sum(List.of(1.5, 2.5)));      // 4.0
    }
}

