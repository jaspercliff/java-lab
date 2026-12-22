package com.jasper.basic.dataType.referenceType.enumType;

/**
 * @author jasper
 * @since 2026-12-10 16:45:40 <br>
 */
public enum Status {
    SUCCESS,
    FAILED,
}

// javap -p Status
// Status 是一个 final class。
// Status 继承 java.lang.Enum<Status>。
// SUCCESS 和 FAILED 是 static final 的枚举对象。
// 编译器自动生成了 values() 和 valueOf()
