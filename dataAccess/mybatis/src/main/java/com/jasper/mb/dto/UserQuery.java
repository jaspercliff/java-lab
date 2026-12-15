package com.jasper.mb.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 知识点：动态 SQL 的查询条件对象（POJO 传参）。
 *
 * <p>覆盖 {@code <if>}（null / 空串 / 字符串相等）、{@code <choose>}、 {@code <where>}/{@code <trim>}、{@code <foreach>}（List 做 IN
 * 查询）、 {@code <bind>}（模糊匹配拼 %）、{@code ${}}（动态排序列）等表达式。
 *
 * <p>坑：OGNL 里 {@code stateCd == 'A'} 中的 'A' 是 char 而非 String， 与 String 比较恒为 false；应写 {@code stateCd == 'A'.toString()}
 * 或用双引号 {@code "A"}。详见 UserMapper.xml 的注释。
 */
@Data
public class UserQuery {

    private String userName;
    private String stateCd;
    private BigDecimal minSalary;
    private BigDecimal maxSalary;

    /** foreach 做 IN (...) 查询 */
    private List<Long> deptIds;

    private String keyword;
    private Boolean onlyActive;

    /** foreach 遍历 Map 演示 */
    private Map<String, Object> extra;

    /** 只允许白名单值，配合 ${} 做动态排序（绝不能直接拼用户输入，防 SQL 注入） */
    private String orderBy;
}
