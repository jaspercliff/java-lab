package com.jasper.mb.typehandler;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 基于 Jackson 的 JSON {@code List<String>} TypeHandler。
 *
 * <p>把 {@code ["vip","early"]} 这样的 VARCHAR 列与 {@code List<String>} 字段互转。 与 Encrypt/Trim 一样只在 resultMap 的 {@code
 * typeHandler=} 上局部指定， 不全局注册（{@code List.class} 太宽泛，注册会污染所有集合字段）。
 *
 * <p>坑：{@code ObjectMapper} 线程安全可复用；读写的异常是 IOException 子类， 必须包装成 {@link SQLException} 才能从 TypeHandler 方法签名抛出。
 * 这里没有使用pg特有jsonb see also PgJsonbListTypeHandler
 */
public class JsonListTypeHandler extends BaseTypeHandler<List<String>> {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final TypeReference<List<String>> TYPE = new TypeReference<>() {};

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, List<String> parameter, JdbcType jdbcType)
            throws SQLException {
        try {
            ps.setString(i, MAPPER.writeValueAsString(parameter));
        } catch (JsonProcessingException e) {
            throw new SQLException("序列化 List<String> 失败", e);
        }
    }

    @Override
    public List<String> getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return parse(rs.getString(columnName));
    }

    @Override
    public List<String> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return parse(rs.getString(columnIndex));
    }

    @Override
    public List<String> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return parse(cs.getString(columnIndex));
    }

    private List<String> parse(String json) throws SQLException {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            return MAPPER.readValue(json, TYPE);
        } catch (JsonProcessingException e) {
            throw new SQLException("反序列化 JSON 数组失败: " + json, e);
        }
    }
}
