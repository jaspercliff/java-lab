package com.jasper.basic.language;

/**
 * @author jasper
 * @since 2026-12-08 <br>
 *     局部变量必须初始化后才能使用。 实例变量和静态变量会使用默认值。<br>
 *     实例变量属于对象实例；静态变量属于类
 */
@SuppressWarnings({"all"})
public class VariableDemo {
    private static int staticCount;
    private int instanceCount;

    public void add(int delta) {
        int localCount = 1;
        instanceCount += delta;
        localCount += delta;
    }

    // 使用 final 声明不能重新赋值的变量。编译期常量通常使用 static final 声明。
    public static final int MAX_SIZE = 100;

    public static int clamp(int value) {
        final int localLimit = 100;
        return Math.clamp(value, 0, localLimit);
    }

    // var 从 JDK 10（Java 10） 开始引入，通过 JEP 286 的局部变量类型推断实现。
    // 局部变量可以使用 var 推断类型，但变量仍然是强类型

    public static void main(String[] args) {
        var name = "Java";
        var numbers = new int[] {1, 2, 3};

        System.out.println(name);
        System.out.println(numbers.length);
        System.out.println(clamp(120));
    }
}
