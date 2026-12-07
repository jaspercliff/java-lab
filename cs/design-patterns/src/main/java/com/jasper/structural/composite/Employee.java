package com.jasper.structural.composite;

public class Employee extends OrganizationComponent {
    public Employee(String name) {
        super(name);
    }

    @Override
    public void print(String indent) {
        System.out.println(indent + "- 员工: " + name);
    }
}
