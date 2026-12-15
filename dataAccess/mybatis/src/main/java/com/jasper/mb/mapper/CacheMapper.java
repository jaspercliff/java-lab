package com.jasper.mb.mapper;

import com.jasper.mb.dto.UserWithRolesDTO;
import org.apache.ibatis.annotations.Param;

/**
 * 知识点：二级缓存专用 Mapper（mapper/CacheMapper.xml）。
 *
 * <p>XML 里声明 {@code <cache type="自定义Cache" eviction="LRU" flushInterval="..." size="..." readOnly="false"/>}。
 * 二级缓存是 namespace 级别：同一 SqlSessionFactory 下的多个 SqlSession 共享，
 * 且必须 commit/close 之后才真正写入（TransactionalCacheManager 在提交时 flush）。</p>
 *
 * <p>专门用一个「跨表 JOIN 的 DTO」做脏读演示：本 namespace 缓存了用户+角色，
 * 但角色表是被别的 namespace（AnnotationCrudMapper）修改的，本 namespace 的缓存
 * 不会被清空，于是读到旧角色名。这是生产里最常见的二级缓存事故。</p>
 */
public interface CacheMapper {

    UserWithRolesDTO selectUserWithRoles(@Param("userId") Long userId);

    /** 同一 namespace 内的写操作：flushCache=true 会清空整个 namespace 的二级缓存。 */
    int updateRoleNameInCacheNamespace(@Param("roleId") Long roleId, @Param("roleName") String roleName);
}
