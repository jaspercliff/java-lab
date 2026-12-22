package com.jasper.basic.language;

public class ControlFlowDemo {

    private ControlFlowDemo() {}

    public static void main(String[] args) {
        int score = 82;

        String level =
                switch (score / 10) {
                    case 9, 10 -> "优秀";
                    case 6, 7, 8 -> "及格";
                    default -> "不及格";
                };
        System.out.println(level);

        for (int i = 1; i <= 10; i++) {
            if (i % 2 == 0) {
                continue;
            }
            if (i > 7) {
                break;
            }
            System.out.println(i);
        }

        Object value = "Java";
        if (value instanceof String text) {
            System.out.println(text.toUpperCase());
        }
    }
}
