package com.jasper.basic.dataType.referenceType.string;

import java.util.HashSet;

/**
 * @author jasper
 * @since 2026-12-13 <br>
 */
public class StringBuilderKeyDemo {
    public static void main(String[] args) {
        HashSet<StringBuilder> set = new HashSet<>();

        StringBuilder key = new StringBuilder("a");
        set.add(key);
        key.append("b");

        System.out.println(set.size()); // 不应依赖可变对象作为集合元素或 Map 键
    }
}
