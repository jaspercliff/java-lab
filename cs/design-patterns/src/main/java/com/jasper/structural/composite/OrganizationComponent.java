package com.jasper.structural.composite;

public abstract class OrganizationComponent {
    protected final String name;

    public OrganizationComponent(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public abstract void print(String indent);
}
