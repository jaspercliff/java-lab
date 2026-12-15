package com.jasper.mb.dto;

import com.jasper.mb.entity.User;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 知识点：{@code <collection>} 的「嵌套结果 JOIN」映射（部门 1:N 用户）。
 * 一次 SQL 把主表 + 从表都查出来，靠 {@code <id>} 去重合并，避免 N+1。
 */
@Data
public class DeptWithUsersDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long deptId;
    private String deptName;
    private List<User> users;
}
