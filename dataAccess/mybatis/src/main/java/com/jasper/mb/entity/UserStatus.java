package com.jasper.mb.entity;

/**
 * 知识点：带业务 code 的枚举。
 *
 * <p>MyBatis 内置两种枚举处理：{@code EnumTypeHandler} 存 {@link #name()}（ACTIVE），
 * {@code EnumOrdinalTypeHandler} 存 {@link #ordinal()}（0/1/2）。二者都不适合「库里
 * 已存在 A/D/L 这种业务编码」的场景，因此本工程另写
 * {@code UserStatusCodeHandler} 用 {@link #getCode()} 与数据库互转。</p>
 *
 * <p>坑：序号枚举一旦调整声明顺序，库里的历史数据就全错，生产禁止用 ordinal 存储。</p>
 */
public enum UserStatus {
    ACTIVE("A"),
    DISABLED("D"),
    LOCKED("L");

    private final String code;

    UserStatus(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static UserStatus of(String code) {
        for (UserStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("未知的用户状态码: " + code);
    }
}
