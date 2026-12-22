package com.jasper.basic.oop.staticDemo;

/**
 * @author jasper
 * @since 2026-12-22 <br>
 */
public class Student {
    private final String name;
    private final int id;
    private static int counter = 0;
    // 可变全局状态
    private static String collegeName = "默认大学";

    public Student(String name) {
        this.name = name;
        this.id = ++counter;
    }

    public static void setCollegeName(String name) {
        collegeName = name;
    }

    public String getInfo() {
        return id + " - " + name + " - " + collegeName;
    }

    public static void main(String[] args) {
        Student.setCollegeName("示例大学");

        Student alice = new Student("Alice");
        Student bob = new Student("Bob");

        System.out.println(alice.getInfo()); // 1 - Alice - 示例大学
        System.out.println(bob.getInfo()); // 2 - Bob - 示例大学
        System.out.println(Student.counter); // 2
    }
}
