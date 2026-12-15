package com.jasper.mb.dto;

import com.jasper.mb.entity.Dept;
import com.jasper.mb.entity.Role;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 知识点：{@code <association>} 两种映射方式与 N+1 对照：
 * <ul>
 *   <li>{@code dept} 用「嵌套结果 JOIN」（一次 SQL）；</li>
 *   <li>{@code roles} 用「嵌套 select + fetchType=lazy」（每个用户再查一次，典型 N+1）。</li>
 * </ul>
 * 也用于演示 {@code column="{userId=id,deptId=dept_id}"} 复合列传参、
 * {@code notNullColumn} / {@code columnPrefix}。
 */
@Data
public class UserDeptDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String userName;
    private Dept dept;
    private List<Role> roles;
}
