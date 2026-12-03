package com.jasper.creational.builder;

/**
 * @author jasper
 * @since 2026-12-02 <br>
 */
public final class BuilderDemo {

    private BuilderDemo() {}

    public static void main(final String[] args) {
        // 复用同一个 Builder 时，之前设置的值会保留
        final Computer.Builder base = Computer.builder().cpu("amd").motherboard("rog");

        final Computer office = base.memory("16g").disk("1t").build();
        final Computer game = base.memory("32g").disk("2t").build();

        System.out.println(office);
        System.out.println(game);
        ComputerLombok computerLombok = ComputerLombok.builder().cpu("intel").build();
        System.out.println(computerLombok);
    }
}
