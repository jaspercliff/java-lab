package com.jasper.basic.oop.classObject;

/**
 * @author jasper
 * @since 2026-12-22 <br>
 */
public class ReferenceParameterDemo {
    public static void changeAge(Person person) {
        person.birthday();
    }

    public static void replace(Person person) {
        // person 被重新赋值，指向新对象。
        person = new Person("New", 1);
    }

    // Java 是值传递（Pass by Value），包括对象参数也是值传递
    public static void main(String[] args) {
        Person alice = new Person("Alice", 20);

        changeAge(alice);
        System.out.println(alice.getAge()); // 21：通过引用修改了同一个对象

        // alice 的引用值被复制给 person。
        replace(alice);
        System.out.println(alice.getAge()); // 21：alice 仍然指向原来的 Alice 对象
    }
}
