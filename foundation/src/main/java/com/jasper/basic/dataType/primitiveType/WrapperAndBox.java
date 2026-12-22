package com.jasper.basic.dataType.primitiveType;

import java.util.ArrayList;
import java.util.List;

/**
 * @author jasper
 * @since 2026-12-13 11:41:17 <br>
 */
public class WrapperAndBox {
    @SuppressWarnings("unused")
    public static void main(String[] args) {
        Integer boxed = 2; // 装箱，等价于 Integer.valueOf(2)
        int primitive = boxed; // 拆箱，等价于 boxed.intValue()
        Integer a = 123;
        Integer b = 123;
        System.out.println(a == b); // true

        Integer c = 128;
        Integer d = 128;
        System.out.println(c == d); // false
        System.out.println(a.equals(b)); // true

        List<Integer> numbers = new ArrayList<>();

        for (int i = 1; i < 50; i++) {
            numbers.add(i); // 自动装箱
        }
        // 和基本类型的比较，自动拆箱
        Integer e = 1;
        System.out.println(e == 1 ? "等于" : "不等于"); // 等于

        System.out.println(a + b); // 自动拆箱，等价于 a.intValue() + b.intValue()

        boolean flag = true;
        Integer value = 0;
        int fallback = 1;

        // 三目运算符会自动拆箱，等价于 flag ? value.intValue() : fallback
        // 这里value 为 null 时会抛出 NullPointerException
        int result = flag ? value : fallback;
        System.out.println(result); // 0
    }
}
