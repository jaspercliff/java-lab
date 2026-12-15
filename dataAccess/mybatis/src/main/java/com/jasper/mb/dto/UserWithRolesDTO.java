package com.jasper.mb.dto;

import com.jasper.mb.entity.Role;
import com.jasper.mb.entity.UserStatus;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 知识点：用户 + 角色列表 DTO，用于两处对照演示：
 * <ol>
 *   <li>多表 JOIN 的「嵌套结果」映射（{@code <collection>} 一次 SQL 搞定）；</li>
 *   <li>二级缓存脏读：由 CacheMapper 缓存整个 DTO，修改 mb_role 表后
 *       缓存不清空，读到的仍是旧 roleName（见 CacheTest / CacheDemo）。</li>
 * </ol>
 */
@Data
public class UserWithRolesDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String userName;
    private String nickName;
    private UserStatus stateCd;
    private LocalDateTime createdAt;
    private List<Role> roles;
}
