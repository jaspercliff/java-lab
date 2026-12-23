package com.jasper.basic.generics;

import java.util.ArrayList;
import java.util.List;

/**
 * @author jasper
 * @since 2026-12-23 <br>
 */
public class LowerBoundDemo {
    public static void addIntegers(List<? super Integer> numbers) {
        numbers.add(1);
        numbers.add(2);
        numbers.add(3);
    }

    public static void main(String[] args) {
        List<Object> objects = new ArrayList<>();
        addIntegers(objects);
        System.out.println(objects); // [1, 2, 3]

        List<Number> nums = new ArrayList<>();
        addIntegers(nums);
        System.out.println(nums); // [1, 2, 3]
    }
}
