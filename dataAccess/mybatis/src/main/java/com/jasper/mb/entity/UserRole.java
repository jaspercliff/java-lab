package com.jasper.mb.entity;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 知识点：中间表 POJO，用于演示「POJO / Map / 单参数 / 多参数 + @Param」几种传参方式，
 * 以及 insert 时 useGeneratedKeys=false 的普通写入。
 */
@Data
public class UserRole implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long userId;
    private Long roleId;
}
