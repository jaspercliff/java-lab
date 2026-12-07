package com.jasper.structural.flyweight;

import java.util.HashMap;
import java.util.Map;

public class FlyweightFactory {
    private static final Map<String, Flyweight> pool = new HashMap<>();

    public static Flyweight getFlyweight(String key) {
        return pool.computeIfAbsent(key, ConcreteFlyweight::new);
    }
}
