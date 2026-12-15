package com.jasper.mb.entity;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 字段命名与 db/migration/V1__create_schema.sql 的下划线列一一对应，靠 {@code mapUnderscoreToCamelCase=true} 自动映射：
 *
 * <pre>
 *   user_name → userName, opt_version → optVersion,  created_at → createdAt ...
 * </pre>
 *
 * <p>三个「故意」设计：
 *
 * <ul>
 *   <li>{@code stateCd} 是 {@link UserStatus} 枚举，全局注册了自定义 handler，自动映射即可解析；
 *   <li>{@code genderOrdinal} 故意不叫 genderNo —— 这样 {@code gender_no} 列不会被自动映射 命中（自动映射只找
 *       genderNo），避免用 EnumTypeHandler 把整数 0/1 当枚举名解析而报错； 该字段只在显式 resultMap 里用 {@code
 *       EnumOrdinalTypeHandler} 映射；
 *   <li>{@code tags} / {@code profile} 是 List/Map，没有全局 handler。配合 {@code
 *       autoMappingUnknownColumnBehavior=NONE}，自动映射会静默跳过它们， 必须由显式 resultMap 指定 JSON TypeHandler
 *       才能填充。
 * </ul>
 *
 * <p>{@code dept} / {@code roles} / {@code orders} 不是数据库列，由 resultMap 的 {@code <association>} /
 * {@code <collection>} 填充（嵌套结果或嵌套 select）。
 */
@Data
public class User implements Serializable {

    @Serial private static final long serialVersionUID = 1L;

    private Long id;
    private Long deptId;
    private String userName;
    private String pwd;
    private String nickName;
    private String avatar;
    private String email;
    private String phone;

    /** 演示「加解密 TypeHandler」：库里存密文，内存里是明文。 */
    private String secret;

    private UserStatus stateCd;
    private Gender genderCd;
    private Gender genderOrdinal;

    /** JSON 数组列 tags，例如 ["vip","early"]。 */
    private List<String> tags;

    /** JSON 对象列 profile，例如 {"city":"SZ","level":3}。 */
    private Map<String, Object> profile;

    private BigDecimal salary;
    private Integer optVersion;
    private Integer delFlag;
    private String kind;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ===== 关联对象（由 resultMap 填充） =====
    private Dept dept;
    private List<Role> roles;
    private List<LabOrder> orders;
}
