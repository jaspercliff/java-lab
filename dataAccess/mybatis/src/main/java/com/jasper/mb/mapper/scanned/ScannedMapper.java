package com.jasper.mb.mapper.scanned;

import org.apache.ibatis.annotations.Select;

/**
 * 知识点：{@code <mappers><package name="...scanned"/></mappers>} 包扫描注册。
 *
 * <p>与 {@code <mapper resource>}（XML）和 {@code <mapper class>}（单个注解接口）并列，
 * 是第三种注册方式。扫描会注册包内所有接口；注意如果同一个接口同时被 XML 的
 * namespace 与 class/package 注册，MapperRegistry 会抛「already known to the MapperRegistry」，
 * 所以本包刻意只放一个独立接口。</p>
 */
public interface ScannedMapper {

    @Select("SELECT COUNT(*) FROM mb_user")
    long countUsers();

    @Select("SELECT current_database()")
    String currentDatabase();
}
