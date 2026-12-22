package com.jasper.basic.dataType.referenceType.enumType;

/**
 * @author jasper
 * @since 2026-12-10 16:46:54 <br>
 */
public class StatusDemo {
    public static void main(String[] args) {
        Status a = Status.SUCCESS;
        Status b = Status.SUCCESS;
        // 枚举常量是 JVM 中唯一的实例，因此可以直接使用 == 比较枚举常量
        System.out.println(a == b);

        // 编译器自动添加的
        for (Status status : Status.values()) {
            System.out.println(status);
        }
        System.out.println(a.name());
        System.out.println(a.ordinal()); // 0
        System.out.println(Status.FAILED.ordinal()); // 1

        Status valueOf = Status.valueOf("SUCCESS");
        System.out.println(valueOf);
    }
}
