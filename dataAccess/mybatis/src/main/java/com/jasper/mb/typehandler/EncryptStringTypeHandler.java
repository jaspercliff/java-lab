package com.jasper.mb.typehandler;

import java.nio.charset.StandardCharsets;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

/**
 * 字段级「加/解密」TypeHandler —— 写入时用 Base64 编码，读出时解码。
 *
 * <p>生产 AES + 密钥管理。 只在 {@code #{secret,typeHandler=...}} 与 resultMap 的 {@code <result property="secret" ...
 * typeHandler="..."/>} 上局部指定。
 *
 * <p>坑：如果库里已有非 Base64 的明文（例如 afterMigrate.sql 直接 INSERT 的值）， 解码会抛异常；因此 afterMigrate.sql 里 secret 列一律留 NULL，往返测试由 Mapper
 * 自己 插入密文再读回。
 */
public class EncryptStringTypeHandler extends BaseTypeHandler<String> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, String parameter, JdbcType jdbcType)
            throws SQLException {
        ps.setString(i, encode(parameter));
    }

    @Override
    public String getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return decode(rs.getString(columnName));
    }

    @Override
    public String getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return decode(rs.getString(columnIndex));
    }

    @Override
    public String getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return decode(cs.getString(columnIndex));
    }

    private String encode(String plain) {
        return Base64.getEncoder().encodeToString(plain.getBytes(StandardCharsets.UTF_8));
    }

    private String decode(String cipher) {
        if (cipher == null || cipher.isEmpty()) {
            return cipher;
        }
        try {
            return new String(Base64.getDecoder().decode(cipher), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("secret 列不是合法 Base64 密文: " + cipher, e);
        }
    }
}
