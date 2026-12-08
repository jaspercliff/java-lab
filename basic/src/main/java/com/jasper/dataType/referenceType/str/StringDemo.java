package com.jasper.dataType.referenceType.str;

import lombok.extern.slf4j.Slf4j;

/**
 * @author jasper
 * @since 2026-12-08 <br>
 */
/**
 * String 不可变性、常量池与构建器演示。
 *
 * <p>观察点：1) String 对象创建后内容不可变，concat/strip 只返回结果而不修改原对象； <br>
 * 2) 字面量进入常量池，intern 可把运行时字符串收敛到同一对象；<br>
 * 3) 大量拼接用 StringBuilder（单线程）或 StringBuffer（线程安全）；<br>
 * 4) 文本块保留换行，比手写转义更易读。
 */
@Slf4j
public class StringDemo {
    public static void main(String[] args) {
        run();
    }

    /** 运行小节：对比不可变性、构建器与常量池行为。 */
    static void run() {
        String original = "java";
        log.info("String 不可变：原值={}，concat 结果={}（原引用内容不变）", original, immutableConcat(original, "21"));

        log.info(
                "StringBuilder={}，StringBuffer={}（后者方法 synchronized）",
                buildWithBuilder("java", "21"),
                buildWithBuffer("java", "21"));

        String pooled = "jasper";
        String runtime = new String("jasper");
        log.info("equals 比较={}，== 比较={}（内容相同不代表同一对象）", contentEquals(pooled, runtime), sameReference(pooled, runtime));
        log.info("intern 后 == 比较={}（字面量与常量池共享同一对象）", internMatchesLiteral(runtime));

        log.info("isBlank(\"{}\")={}，strip(\"{}\")=\"{}\"", "   ", isBlank("   "), "  hi  ", strip("  hi  "));
        log.info("文本块内容={}（保留换行，无需手写转义）", textBlockContent());
        log.info("观察点：String 不可变，字面量与 intern 可复用常量池对象；大量拼接用 StringBuilder，比较内容用 equals");
    }

    /** concat 返回拼接结果而不修改原字符串；内容未变时 JDK 可复用原引用。 */
    public static String immutableConcat(String original, String extra) {
        return original.concat(extra);
    }

    /** 单线程拼接优先选择 StringBuilder。 */
    public static String buildWithBuilder(String prefix, String suffix) {
        return new StringBuilder().append(prefix).append(suffix).toString();
    }

    /** 多线程共享拼接场景使用 StringBuffer（方法 synchronized）。 */
    public static String buildWithBuffer(String prefix, String suffix) {
        return new StringBuffer().append(prefix).append(suffix).toString();
    }

    /** 内容相等：字符串比较必须使用 equals。 */
    public static boolean contentEquals(String left, String right) {
        return left.equals(right);
    }

    /** 引用相等：内容相同不代表同一对象。 */
    public static boolean sameReference(String left, String right) {
        return left == right;
    }

    /** intern 后是否与常量池中字面量共享同一引用。 */
    public static boolean internMatchesLiteral(String value) {
        return value.intern() == "jasper";
    }

    /** Java 11+：isBlank 判断空白字符，比 trim().isEmpty() 更准确。 */
    public static boolean isBlank(String value) {
        return value.isBlank();
    }

    /** Java 11+：strip 按 Unicode 规则去首尾空白，trim 只处理 <= U+0020。 */
    public static String strip(String value) {
        return value.strip();
    }

    /** 文本块内容直接写在使用处，并保留结尾换行。 */
    public static String textBlockContent() {
        return """
        line-1
        line-2
        """;
    }
}
