package com.jasper.structural.composite;

public class CompositeDemo {
    public static void main(String[] args) {
        Department root = new Department("技术中心");
        Department backend = new Department("后端组");
        backend.add(new Employee("小明"));
        backend.add(new Employee("阿红"));
        Department frontend = new Department("前端组");
        frontend.add(new Employee("小张"));
        root.add(backend);
        root.add(frontend);
        root.add(new Employee("CTO"));

        root.print("");
    }
}
