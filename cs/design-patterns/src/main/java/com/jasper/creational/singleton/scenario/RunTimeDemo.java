package com.jasper.creational.singleton.scenario;

/**
 * @author jasper
 * @since 2026-12-01 22:40:17 <br>
 */
public class RunTimeDemo {
    public static void main(String[] args) {
        Runtime r1 = Runtime.getRuntime();
        Runtime r2 = Runtime.getRuntime();

        System.out.println(r1 == r2);

        long freeMemory = r1.freeMemory();
        System.out.println("Free: " + freeMemory / 1024 / 1024 + " MB");
    }
}
