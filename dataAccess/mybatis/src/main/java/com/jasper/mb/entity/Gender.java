package com.jasper.mb.entity;

/**
 * 知识点：普通枚举，用于对照演示三种枚举处理方式：
 * <ul>
 *   <li>{@code gender_cd} 列用内置 {@code EnumTypeHandler} 存 name（MALE/FEMALE）；</li>
 *   <li>{@code gender_no} 列用内置 {@code EnumOrdinalTypeHandler} 存序号（0/1）；</li>
 *   <li>{@code state_cd} 列用自定义 {@code UserStatusCodeHandler} 存业务 code。</li>
 * </ul>
 */
public enum Gender {
    MALE,
    FEMALE
}
