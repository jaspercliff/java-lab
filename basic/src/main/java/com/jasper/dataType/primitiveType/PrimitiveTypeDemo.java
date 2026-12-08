package com.jasper.dataType.primitiveType;

import lombok.extern.slf4j.Slf4j;

/**
 * 原始类型与包装类型演示。
 * 整数类型：byte 8/short/int/long  浮点类型：float/double
 * char 16 boolean 2
 * <p>观察点：1) 自动装箱走 {@code Integer.valueOf}，默认缓存范围内复用对象，缓存外通常新建； <br>
 * 2) int 溢出会静默回绕，精确计算要用 Math.addExact；<br>
 * 3) 窄化转换直接截断低位。
 *
 * <p>静态辅助方法保持无副作用，便于测试直接断言 demo 中观察到的现象。
 */
@Slf4j
public final class PrimitiveTypeDemo {
    public static void main(String[] args) {
        run();
    }

    /** 运行小节：所有输出走 SLF4J，日志模板直接写在使用处。 */
    public static void run() {
        //noinspection UnnecessaryBoxing
        log.info("原始类型 int={}，包装类型 Integer={}（自动装箱）", 42, Integer.valueOf(42));
        log.info("装箱缓存边界：127 的 == 比较={}，128 的 == 比较={}",
                wrappersCached(127), wrappersCached(128));
        log.info("{} + 1 溢出后={}（精确计算请用 Math.addExact）",
                Integer.MAX_VALUE, overflowByOne());
        log.info("宽化 long={}，窄化 int={}（窄化直接截断低位）",
                widen(42), narrow(4_294_967_297L));
        log.info("观察点：包装类型是对象，== 比较引用；默认配置下 -128~127 的装箱值复用对象，比较内容必须用 equals");
    }

    /** 两次独立装箱是否为同一引用；默认配置下缓存内为 true、缓存外通常为 false。 */
    public static boolean wrappersCached(int value) {
        //noinspection ExpressionComparedToItself
        return Integer.valueOf(value) == Integer.valueOf(value);
    }

    /** int 上界加一后的回绕值。 */
    public static int overflowByOne() {
        //noinspection NumericOverflow
        return Integer.MAX_VALUE + 1;
    }

    /** 宽化：int -> long，无信息损失。 */
    public static long widen(int value) {
        return value;
    }

    /** 窄化：long -> int，仅保留低位。 */
    public static int narrow(long value) {
        return (int) value;
    }
}
