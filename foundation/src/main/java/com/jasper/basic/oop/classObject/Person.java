package com.jasper.basic.oop.classObject;

/**
 * @author jasper
 * @since 2026-12-22 <br>
 */
public class Person {
    private final String name;
    private int age;

    public Person(String name, int age) {
        this.name = name;
        this.age = age;
    }

    public void birthday() {
        age++;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }
}
