package com.jasper.collections.enumColl;

import java.util.EnumMap;

/**
 * @author jasper
 * @since 2026-12-10 <br>
 *     see also {@link com.jasper.behavioral.strategy.RegisterService}
 */
public class EnumMapExample {
    public enum Color {
        RED,
        BLACK,
        BLUE;
    }

    public static void main(String[] args) {
        EnumMap<Color, String> enumMap = new EnumMap<>(Color.class);
        enumMap.put(Color.RED, "color is red");
        enumMap.put(Color.BLACK, "color is black");
        enumMap.put(Color.BLUE, "color is blue");

        System.out.println(enumMap.size()); // 3
        System.out.println(enumMap); // {RED=color is red, BLACK=color is black, BLUE=color is blue}

        System.out.println("key: " + Color.RED + " Value:" + enumMap.get(Color.RED));
        System.out.println("Does enumMap has " + Color.BLUE + " :" + enumMap.containsValue("color is red"));

        System.out.println("-----------------------------------");
        System.out.println("key/value mapping is " + enumMap.entrySet());
        System.out.println("keySet " + enumMap.keySet());
        System.out.println("values " + enumMap.values());

        System.out.println("----------");
        enumMap.replaceAll((key, oldValue) -> oldValue + "  jasper");
        System.out.println(enumMap.entrySet());
    }
}
