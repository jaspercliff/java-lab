package com.jasper.mb.mapper;

import java.util.List;
import java.util.Map;

/**
 * 知识点：databaseIdProvider 与 PG 数据库对象。
 *
 * <p>mybatis-config.xml 里 {@code <databaseIdProvider type="DB_VENDOR">} 把
 * DatabaseMetaData#getDatabaseProductName() = "PostgreSQL" 映射成 {@code pg}。
 * XML 中带 {@code databaseId="mysql"} 的语句当前环境<strong>根本不会被注册</strong>
 * （不是运行时判断），所以测试可以用 {@code configuration.hasStatement(...)} 断言。</p>
 */
public interface VendorMapper {

    /** 只在 databaseId=pg 时注册的语句。 */
    String selectVersionPg();

    /** 只在 databaseId=mysql 时注册：本工程连 PG，该语句不会被加载，不要直接调用。 */
    String selectVersionMysql();

    /** 不带 databaseId 的通用语句，任何厂商都会注册。 */
    String selectVersionAny();

    /** PG 函数返回结果集；{@code CALL} 与 {@code SELECT * FROM f()} 的区别见 XML 注释。 */
    List<Map<String, Object>> selectFromPgFunction();
}
