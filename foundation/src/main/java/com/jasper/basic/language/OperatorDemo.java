package com.jasper.basic.language;

public class OperatorDemo {

    private OperatorDemo() {}

    public static void main(String[] args) {
        arithmeticOperators();
        System.out.println("=====");
        unaryOperators();
        System.out.println("=====");
        relationalAndLogicalOperators();
        System.out.println("=====");
        bitwiseAndShiftOperators();
        System.out.println("=====");
        assignmentOperators();
        System.out.println("=====");
        conditionalAndTypeOperators();
        System.out.println("=====");
        lambdaAndMethodReference();
        System.out.println("=====");
        accessAndCreationSyntax();
        System.out.println("=====");
        oddEvenJudge();
    }

    private static void arithmeticOperators() {
        int a = 10;
        int b = 3;

        show("a + b", a + b);
        show("a - b", a - b);
        show("a * b", a * b);
        show("a / b (integer division)", a / b);
        show("a % b", a % b);
        show("\"Java\" + 21", "Java" + 21);
    }

    private static void unaryOperators() {
        int value = 5;
        show("+value", +value);
        show("-value", -value);
        show("~value", ~value); // -6 = -a -1
        show("!true", !true);

        int prefix = 5;
        show("++prefix", ++prefix); // 6
        show("prefix after ++prefix", prefix); // 6

        int postfix = 5;
        show("postfix++ (value before increment)", postfix++); // 5
        show("postfix after postfix++", postfix); // 6
        show("--prefix", --prefix); // 5
        show("postfix-- (value before decrement)", postfix--); // 6
        show("postfix after postfix--", postfix); // 5
    }

    @SuppressWarnings("unused")
    private static void relationalAndLogicalOperators() {
        int a = 5;
        int b = 3;

        show("a == b", a == b);
        show("a != b", a != b);
        show("a > b", a > b);
        show("a >= b", a >= b);
        show("a < b", a < b);
        show("a <= b", a <= b);
        show("true && false", true && false);
        show("true || false", true || false);
        show("!false", !false);

        // && 和 || 会短路：右侧表达式只有在需要时才执行。
        show("false && rightSide()", false && rightSide());
        show("true || rightSide()", true || rightSide());
    }

    private static void bitwiseAndShiftOperators() {
        int a = 5; // 二进制 0101
        int b = 3; // 二进制 0011

        show("a & b", a & b); // 1
        show("a | b", a | b); // 7
        show("a ^ b", a ^ b); // 6
        show("a << 1", a << 1); // 1010=10
        show("a >> 1", a >> 1); // 0010=2
        show("a >>> 1", a >>> 1); // 0010 = 2
        show("-8 >> 2 (sign extension)", -8 >> 2); // 1..1 1000 补码 1..1 1110 =1..0 0001 = -2
        show("-8 >>> 2 (zero fill)", -8 >>> 2); // 0011 1..1 1110 = 0011 1..1 1110 = 1073741822
        System.out.println(Integer.toBinaryString(-8 >>> 2));

        boolean left = true;
        boolean right = false;
        show("left & right (boolean)", left & right);
        show("left | right (boolean)", left | right);
        show("left ^ right (boolean)", left ^ right);
    }

    private static void assignmentOperators() {
        int value;
        value = 10;
        show("value = 10", value);
        value += 3;
        show("value += 3", value);
        value -= 2;
        show("value -= 2", value);
        value *= 2;
        show("value *= 2", value);
        value /= 4;
        show("value /= 4", value);
        value %= 3;
        show("value %= 3", value);

        int bits = 5;
        bits &= 3;
        show("bits &= 3", bits);
        bits |= 8;
        show("bits |= 8", bits);
        bits ^= 1;
        show("bits ^= 1", bits);
        bits <<= 1;
        show("bits <<= 1", bits);
        bits >>= 1;
        show("bits >>= 1", bits);
        bits >>>= 1;
        show("bits >>>= 1", bits);
    }

    private static void conditionalAndTypeOperators() {
        int score = 85;
        String level = score >= 60 ? "及格" : "不及格";
        show("score >= 60 ? ... : ...", level);

        Object value = "Java";
        show("value instanceof String", value instanceof String);
        if (value instanceof String text) {
            show("pattern variable text", text);
        }

        double decimal = 3.9;
        // 强制类型转换语法，不会进行四舍五入；数值转窄类型可能丢失信息
        show("(int) decimal (cast)", (int) decimal);
    }

    private static void lambdaAndMethodReference() {
        Runnable lambda = () -> show("lambda expression (->)", "executed");
        lambda.run();

        Runnable methodReference = OperatorDemo::printMethodReference;
        methodReference.run();
    }

    private static boolean rightSide() {
        show("right side evaluated", true);
        return true;
    }

    private static void printMethodReference() {
        show("method reference (::)", "executed");
    }

    private static void accessAndCreationSyntax() {
        int[] numbers = new int[] {10, 20};
        show("array access numbers[0]", numbers[0]);
        show("member access numbers.length", numbers.length);
        show("method invocation String.valueOf", String.valueOf(numbers[1]));
        show("object creation new StringBuilder()", new StringBuilder("Java").toString());
    }

    private static void oddEvenJudge() {
        int a = 5, b = 6; // 0101 0001  0110 0001
        System.out.println((a & 1) == 1); // odd true
        System.out.println((b & 1) == 1); // even false
    }

    private static void show(String expression, Object result) {
        System.out.printf("%-38s = %s%n", expression, result);
    }
}
