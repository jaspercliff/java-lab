package com.jasper.structural.flyweight;

public class FlyweightDemo {
    public static void main(String[] args) {
        Flyweight fw1 = FlyweightFactory.getFlyweight("姓名");
        Flyweight fw2 = FlyweightFactory.getFlyweight("姓名"); // 共享同一个对象！

        fw1.operation("张三");
        fw2.operation("李四");
    }
}
