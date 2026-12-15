package com.jasper.mb.mapper;

import com.jasper.mb.dto.DeptWithUsersDTO;
import com.jasper.mb.entity.Dept;
import com.jasper.mb.entity.Role;

import java.util.List;
import java.util.Map;

/**
 * 知识点：第二个 XML Mapper（mapper/DeptMapper.xml）。有三重作用：
 * <ol>
 *   <li>{@code <collection>} 嵌套结果 JOIN 映射部门 → 用户；</li>
 *   <li>提供被 UserMapper 的 {@code <association select="...">} / {@code <collection select="...">}
 *       跨 namespace 引用的「嵌套 select」语句，用于演示 N+1 与延迟加载；</li>
 *   <li>XML 里用 {@code <cache-ref namespace="...CacheMapper"/>}，演示多个 namespace
 *       共享同一块二级缓存（也因此这两个 namespace 的写操作会互相清空缓存）。</li>
 * </ol>
 */
public interface DeptMapper {

    /** 嵌套 select：按 id 查部门。 */
    Dept selectDeptById(Long id);

    /** 嵌套 select：按用户 id 查角色（典型 N+1 的第二段 SQL）。 */
    List<Role> selectRolesByUserId(Long userId);

    /**
     * 知识点：{@code <collection column="{userId=id,deptId=dept_id}" select="..."/>} 复合列传参。
     *
     * <p>嵌套 select 收到的是 Map（MyBatis 按 column 表达式组装），所以方法参数必须声明
     * 成 Map / 带 @Param 的多参数形式；若写成单个 Long，反射调用会直接抛参数类型不匹配。</p>
     */
    List<Role> selectRolesByComposite(Map<String, Object> params);

    /** 一次 JOIN 查出部门 + 用户列表，靠 {@code <id>} 去重合并。 */
    List<DeptWithUsersDTO> selectDeptWithUsers();

    List<Dept> selectAll();
}
