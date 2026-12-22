package com.jasper.basic.exception;

import java.io.IOException;

/**
 * @author jasper
 * @since 2026-12-22 <br>
 */
public class CheckedExample {
    public static void main(String[] args) {
        try {
            readConfig();
        } catch (IOException e) {
            System.err.println("读取配置失败: " + e.getMessage());
        }
    }

    private static void readConfig() throws IOException {
        throw new IOException("config not found");
    }
}
