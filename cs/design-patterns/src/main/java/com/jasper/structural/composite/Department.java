package com.jasper.structural.composite;

import java.util.ArrayList;
import java.util.List;

public class Department extends OrganizationComponent {
    private final List<OrganizationComponent> subordinates = new ArrayList<>();

    public Department(String name) {
        super(name);
    }

    public void add(OrganizationComponent component) {
        subordinates.add(component);
    }

    public void remove(OrganizationComponent component) {
        subordinates.remove(component);
    }

    @Override
    public void print(String indent) {
        System.out.println(indent + "+ 部门: " + name);
        subordinates.forEach(c -> c.print(indent + "  "));
    }
}
