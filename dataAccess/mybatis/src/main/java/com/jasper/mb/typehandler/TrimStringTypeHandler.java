package com.jasper.mb.typehandler;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

/**
 * 知识点：字符串 trimming TypeHandler（写入前 trim、读出后 trim）。
 *
 * <p><strong>没有全局注册</strong>：{@code @MappedTypes(String.class)} 会覆盖所有 String 列的默认处理，副作用太大。本类只在 UserMapper.xml 的 {@code
 * <result property="nickName" ... typeHandler="...TrimStringTypeHandler"/>} 与 {@code #{nickName,typeHandler=...}}
 * 上局部指定，演示「在 resultMap 与 #{} 上指定 handler」。
 *
 * <p>see @code chooseForeachTrimAndRawOrder
 */
public class TrimStringTypeHandler extends BaseTypeHandler<String> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, String parameter, JdbcType jdbcType)
            throws SQLException {
        ps.setString(i, parameter.trim());
    }

    @Override
    public String getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return trim(rs.getString(columnName));
    }

    @Override
    public String getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return trim(rs.getString(columnIndex));
    }

    @Override
    public String getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return trim(cs.getString(columnIndex));
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
