package com.jasper.mb.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 知识点：聚合统计 DTO（GROUP BY + resultType 自动映射 + 列名别名解决冲突）。
 * 也用于 {@code @MapKey} 返回 Map、自定义 ResultHandler 逐行处理等演示。
 */
@Data
public class DeptStatDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String deptName;
    private Long userCount;
    private BigDecimal totalSalary;
}
