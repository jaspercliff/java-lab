package com.jasper.mb.mapper.annotation;

import com.jasper.mb.entity.User;
import org.apache.ibatis.annotations.CacheNamespaceRef;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Flush;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.SelectKey;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.executor.BatchResult;

import java.util.List;

/**
 * 知识点：写操作注解全家桶 + @CacheNamespaceRef。
 *
 * <p>覆盖 @Insert / @Update / @Delete / @Options(useGeneratedKeys) / @SelectKey(before)
 * / @Flush。{@code @CacheNamespaceRef} 指向 AnnotationMapper 的 namespace，
 * 两个接口共享同一块二级缓存 —— 这正是「写操作会清空别人缓存」的机制来源。</p>
 *
 * <p>本接口还专门提供 {@link #updateRoleName}：它在 CacheMapper 之外的 namespace，
 * 用它改 mb_role 不会清空 CacheMapper 的二级缓存，用来演示跨表脏读。</p>
 */
@CacheNamespaceRef(name = "com.jasper.mb.mapper.annotation.AnnotationMapper")
public interface AnnotationCrudMapper {

    /** 知识点：@Options 等价于 XML 的 useGeneratedKeys + keyProperty + flushCache。 */
    @Insert("INSERT INTO mb_user (user_name, pwd, state_cd, created_at) "
            + "VALUES (#{userName}, #{pwd}, #{stateCd}, CURRENT_TIMESTAMP)")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id",
            flushCache = Options.FlushCachePolicy.TRUE)
    int insertWithOptions(User user);

    /** 知识点：@SelectKey(before=true) 先用 PG 序列取号再插入，与自增回填对照。 */
    @Insert("INSERT INTO mb_user (id, user_name, pwd, state_cd, created_at) "
            + "VALUES (#{id}, #{userName}, #{pwd}, #{stateCd}, CURRENT_TIMESTAMP)")
    @SelectKey(statement = "SELECT nextval('mb_user_seq')", keyProperty = "id",
            before = true, resultType = Long.class)
    int insertWithSelectKey(User user);

    @Update("UPDATE mb_user SET nick_name = #{nickName} WHERE id = #{id}")
    int updateNickName(@Param("id") Long id, @Param("nickName") String nickName);

    /** 跨 namespace 改角色名：CacheMapper 的二级缓存感知不到这次更新。 */
    @Update("UPDATE mb_role SET role_name = #{roleName} WHERE id = #{roleId}")
    int updateRoleName(@Param("roleId") Long roleId, @Param("roleName") String roleName);

    @Delete("DELETE FROM mb_user WHERE id = #{id}")
    int deleteById(Long id);

    /** 知识点：@Flush 在 ExecutorType.BATCH 下把暂存的语句一次性刷到数据库。 */
    @Flush
    List<BatchResult> flush();
}
