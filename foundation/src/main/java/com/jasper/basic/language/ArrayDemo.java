package com.jasper.basic.language;

import java.util.Arrays;

public class ArrayDemo {

    private ArrayDemo() {}

    public static void main(String[] args) {
        int[] numbers = {3, 1, 2};
        int[] copy = Arrays.copyOf(numbers, numbers.length);

        Arrays.sort(numbers);

        System.out.println(Arrays.toString(numbers));
        System.out.println(Arrays.toString(copy));
        System.out.println(Arrays.binarySearch(numbers, 2));

        int[] source = {1, 2, 3, 4, 5};
        int[] target = new int[3];

        System.arraycopy(source, 1, target, 0, 3);
        System.out.println(Arrays.toString(target)); // [2, 3, 4]

        int[][] matrix = {
            {1, 2, 3},
            {4, 5}
        };
        System.out.println(matrix[0][1]);
        System.out.println(matrix.length);
    }
}
