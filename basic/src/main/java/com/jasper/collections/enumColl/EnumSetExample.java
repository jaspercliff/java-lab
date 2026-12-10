package com.jasper.collections.enumColl;

import java.util.EnumSet;

/**
 * @author jasper
 * @since 2026-12-10 <br>
 */
public class EnumSetExample {
    public enum Permission {
        READ,
        WRITE,
        DELETE,
        ADMIN,
    }

    public static void main(String[] args) {
        EnumSet<Permission> perms = EnumSet.of(Permission.READ, Permission.WRITE);
        System.out.println(perms); // [READ, WRITE]
        System.out.println(perms.contains(Permission.READ)); // true

        EnumSet<Permission> all = EnumSet.allOf(Permission.class);
        System.out.println(all); // [READ, WRITE, DELETE, ADMIN]

        EnumSet<Permission> complement = EnumSet.complementOf(perms); // 补集
        System.out.println(complement); // [DELETE, ADMIN]
    }
}
