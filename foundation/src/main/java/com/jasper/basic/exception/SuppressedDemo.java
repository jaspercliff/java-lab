package com.jasper.basic.exception;

/**
 * @author jasper
 * @since 2026-12-22 <br/>
 */
public class SuppressedDemo {
    static class BadResource implements AutoCloseable {
        @Override
        public void close() {
            throw new IllegalStateException("关闭失败");
        }
    }

    public static void main(String[] args) {
        try (BadResource resource = new BadResource()) {
            throw new RuntimeException("业务失败");
        } catch (RuntimeException e) {
            System.out.println("主异常: " + e.getMessage());
            for (Throwable suppressed : e.getSuppressed()) {
                System.out.println("抑制异常: " + suppressed.getMessage());
            }
        }
    }
}

