package com.jasper.basic.generics;

/**
 * @author jasper
 * @since 2026-12-23 <br>
 */
public class Box<T> {
    private T value;

    public Box(T value) {
        this.value = value;
    }

    public T get() {
        return value;
    }

    public void set(T value) {
        this.value = value;
    }

    public static void main(String[] args) {
        Box<String> textBox = new Box<>("hello");
        Box<Integer> numberBox = new Box<>(100);

        String text = textBox.get();
        Integer number = numberBox.get();
        System.out.println(text + ", " + number);
    }
}
