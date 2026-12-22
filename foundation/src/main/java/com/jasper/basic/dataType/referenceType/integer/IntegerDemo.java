package com.jasper.basic.dataType.referenceType.integer;

@SuppressWarnings("all")
public class IntegerDemo {
    public static void main(String[] args) {
        final Integer i = 127;
        final Integer j = 127;
        System.out.println(i==j);
        final Integer a = 128;
        final Integer b = 128;
        System.out.println(a==b);
    }
}
