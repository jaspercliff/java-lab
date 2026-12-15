package com.jasper.mb.entity;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 知识点：部门 POJO。刻意不放 {@code List<User> users} —— User 里已经持有
 * {@code Dept dept}，双向引用会让 Lombok 生成的 toString()/equals() 无限递归。
 * 「一对多」演示交给 {@code DeptWithUsersDTO} 承载（见 dto 包）。
 */
@Data
public class Dept implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String deptName;
    private String location;
    private LocalDateTime createdAt;
}
