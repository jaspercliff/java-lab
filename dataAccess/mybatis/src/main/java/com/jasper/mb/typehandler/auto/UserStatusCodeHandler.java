package com.jasper.mb.typehandler.auto;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;

import com.jasper.mb.entity.UserStatus;

/**
 * {@code @MappedTypes} + {@code @MappedJdbcTypes} 注解式全局注册。 负责处理哪些 Java 类型，以及哪些 JDBC 类型
 *
 * <p>mybatis-config.xml 里 {@code <typeHandlers><package name="...auto"/></typeHandlers>} 会扫描本类，并依据注解把它注册成 {@code
 * UserStatus} 类型的默认处理器。 于是所有 {@code UserStatus} 字段（含 DTO、自动映射、#{...} 无显式 handler）都自动 走本类，把枚举的 {@link
 * UserStatus#getCode()}（A/D/L）写入数据库。
 *
 * <p>{@code includeNullJdbcType = true} 让 {@code #{stateCd}} 这种没写 jdbcType 的参数也能命中本 handler（否则只注册 VARCHAR/CHAR 两个
 * jdbcType 键）。
 *
 * <p>坑：单独放在 {@code auto} 子包，是因为 {@code <package>} 会扫描包内 <strong>所有</strong> TypeHandler 并注册；若把 trim / 加密 / JSON handler
 * 也放进去， 它们的 {@code @MappedTypes(String.class|List.class|Map.class)} 会覆盖全局同类型处理， 影响所有普通字段。故那些 handler 只在 XML 里用 {@code
 * typeHandler=} 局部指定。
 */
@MappedTypes(UserStatus.class)
@MappedJdbcTypes(
        value = {JdbcType.VARCHAR, JdbcType.CHAR},
        includeNullJdbcType = true)
public class UserStatusCodeHandler extends BaseTypeHandler<UserStatus> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, UserStatus parameter, JdbcType jdbcType)
            throws SQLException {
        ps.setString(i, parameter.getCode());
    }

    // 列名
    @Override
    public UserStatus getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return toStatus(rs.getString(columnName));
    }

    // 列索引
    @Override
    public UserStatus getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return toStatus(rs.getString(columnIndex));
    }

    // 存储过程
    @Override
    public UserStatus getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return toStatus(cs.getString(columnIndex));
    }

    private UserStatus toStatus(String code) {
        return code == null ? null : UserStatus.of(code);
    }
}
