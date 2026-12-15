package com.jasper.mb.entity;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 知识点：角色 POJO。用于 {@code <collection>} 一对多、多表 JOIN 映射，
 * 以及「多表关联导致二级缓存脏读」演示（改 mb_role 不会清 mb_user 的缓存）。
 */
@Data
public class Role implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String roleName;
    private String roleKey;
    private String remark;
}
