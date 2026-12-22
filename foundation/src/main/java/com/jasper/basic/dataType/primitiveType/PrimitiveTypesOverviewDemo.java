package com.jasper.basic.dataType.primitiveType;

import lombok.extern.slf4j.Slf4j;

/**
 * 基本类型直接保存值而不是对象，不能为 null，每种类型都有固定的位宽和取值范围：<br>
 * 整数 byte(8)/short(16)/int(32)/long(64)，浮点 float(32)/double(64)，字符 char(16)，布尔 boolean 由jvm实现
 *
 * <p>1) 字段未赋值时取默认值，局部变量未赋值则无法通过编译；<br>
 * 2) byte/short/char 参与运算会先提升为 int；<br>
 * 3) 窄化转换直接截断高位；<br>
 * 4) float/double 用二进制表示小数，存在精度误差，金额计算用 BigDecimal。
 */
@Slf4j
public final class PrimitiveTypesOverviewDemo {
    public static void main(String[] args) {
        run();
    }

    /** 运行小节：所有输出走 SLF4J，日志模板直接写在使用处。 */
    public static void run() {
        logSizesAndRanges();
        logDefaultValues();
        logLiterals();
        logPromotionAndCasting();
        logFloatPrecision();
    }

    /** 各类型的位宽与极值。 */
    private static void logSizesAndRanges() {
        log.info("byte    {} 位，范围 {} ~ {}", Byte.SIZE, Byte.MIN_VALUE, Byte.MAX_VALUE);
        log.info("short   {} 位，范围 {} ~ {}", Short.SIZE, Short.MIN_VALUE, Short.MAX_VALUE);
        log.info("int     {} 位，范围 {} ~ {}", Integer.SIZE, Integer.MIN_VALUE, Integer.MAX_VALUE);
        log.info("long    {} 位，范围 {} ~ {}", Long.SIZE, Long.MIN_VALUE, Long.MAX_VALUE);
        log.info("float   {} 位，范围 {} ~ {}，有效数字约 7 位", Float.SIZE, -Float.MAX_VALUE, Float.MAX_VALUE);
        log.info("double  {} 位，范围 {} ~ {}，有效数字约 15~16 位", Double.SIZE, -Double.MAX_VALUE, Double.MAX_VALUE);
        log.info("char    {} 位，范围 {} ~ {}（无符号）", Character.SIZE, (int) Character.MIN_VALUE, (int) Character.MAX_VALUE);
        log.info("boolean 只有 true/false，JVM 规范未规定固定位宽");
    }

    /** 成员字段不赋值时自动取默认值。 */
    private static void logDefaultValues() {
        DefaultValues values = new DefaultValues();
        log.info(
                "字段默认值：byte={} short={} int={} long={} float={} double={} char={}（码点 {}） boolean={}",
                values.byteValue,
                values.shortValue,
                values.intValue,
                values.longValue,
                values.floatValue,
                values.doubleValue,
                values.charValue,
                (int) values.charValue,
                values.booleanValue);
    }

    /** 常见字面量写法。 */
    private static void logLiterals() {
        int binary = 0b1010;
        int octal = 010;
        int hex = 0xFF;
        int underscored = 1_000_000;

        long longValue = 10_000_000_000L;
        float floatValue = 3.14F;
        double doubleValue = 3.14;

        char letter = 'A';
        char chinese = '\u4e2d';
        boolean flag = true;

        log.info("int 字面量：二进制 {}=0b1010，八进制 {}=010，十六进制 {}=0xFF，下划线 {}=1_000_000", binary, octal, hex, underscored);
        log.info("long 字面量：{}，float 字面量：{}（必须带 F，否则按 double 处理），double 字面量：{}", longValue, floatValue, doubleValue);
        log.info("char 字面量：{}={}，中文：{}={}，boolean 字面量：{}", letter, (int) letter, chinese, (int) chinese, flag);
        log.info("double 特殊值：正无穷 {}，NaN {}", Double.POSITIVE_INFINITY, Double.NaN);
        log.info("float 也能表示特殊值：正无穷 {}，NaN {}", Float.POSITIVE_INFINITY, Float.NaN);
    }

    /** 运算提升与窄化转换。 */
    private static void logPromotionAndCasting() {
        byte byteValue = 100;
        // byte 相加时先提升为 int，结果必须用 int 接收
        int sum = byteValue + byteValue;
        log.info("byte 100 + 100 提升为 int：{}", sum);

        // 200 超出 byte 范围，强制转换只保留低 8 位
        byte truncated = (byte) 200;
        log.info("(byte) 200 = {}（超出范围后被截断）", truncated);

        char letter = 'A';
        int code = letter + 1;
        char next = (char) code;
        log.info("'A' 的码点 {}，加一后转回 char 为 {}", code, next);
    }

    /** 浮点精度问题。 */
    private static void logFloatPrecision() {
        double result = 0.1 + 0.2;
        log.info("0.1 + 0.2 = {}，与 0.3 相等={}", result, result == 0.3);
        log.info("浮点数用二进制表示小数，无法精确表示 0.1；金额等精确计算必须使用 BigDecimal");
    }

    /** 未赋值的成员字段，用于观察默认值。 */
    private static final class DefaultValues {
        private byte byteValue;
        private short shortValue;
        private int intValue;
        private long longValue;
        private float floatValue;
        private double doubleValue;
        private char charValue;
        private boolean booleanValue;
    }
}
