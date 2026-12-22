package com.jasper.basic.oop.classObject;

/**
 * @author jasper
 * @since 2026-12-22 <br>
 */
public class ClassObjectDemo {
    public static void main(String[] args) {
        Person alice = new Person("Alice", 20);
        Person bob = new Person("Bob", 30);

        alice.birthday();

        System.out.println(alice.getName() + ": " + alice.getAge()); // Alice: 21
        System.out.println(bob.getName() + ": " + bob.getAge()); // Bob: 30
        System.out.println(alice == bob); // false
    }
}
