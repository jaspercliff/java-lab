package com.jasper.basic.language;

public class MethodDemo {

    private final String name;

    public MethodDemo(String name) {
        this.name = name;
    }

    public int add(int a, int b) {
        return a + b;
    }

    public int sum(int... values) {
        int result = 0;
        for (int value : values) {
            result += value;
        }
        return result;
    }

    public String name() {
        return name;
    }

    public static void main(String[] args) {
        MethodDemo demo = new MethodDemo("Java");
        System.out.println(demo.name());
        System.out.println(demo.add(10, 20));
        System.out.println(demo.sum(1, 2, 3, 4));
    }
}
