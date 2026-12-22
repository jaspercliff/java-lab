package com.jasper.basic.exception;

import java.io.IOException;

/**
 * @author jasper
 * @since 2026-12-22 <br>
 */
public class CatchOrderDemo {
    public static void main(String[] args) {
        try {
            throw new java.io.FileNotFoundException("missing");
        } catch (java.io.FileNotFoundException e) {
            System.out.println("具体异常: " + e.getMessage());
        } catch (
                @SuppressWarnings("hiding")
                IOException e) {
            System.out.println("父类异常: " + e.getMessage());
        }
    }
}
