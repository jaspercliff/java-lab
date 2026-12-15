package com.jasper.mb.mapper.annotation;

import com.jasper.mb.dto.UserBrief;
import com.jasper.mb.entity.Dept;
import com.jasper.mb.entity.Role;
import com.jasper.mb.entity.User;
import com.jasper.mb.entity.VipUser;
import org.apache.ibatis.annotations.Arg;
import org.apache.ibatis.annotations.CacheNamespace;
import org.apache.ibatis.annotations.Case;
import org.apache.ibatis.annotations.ConstructorArgs;
import org.apache.ibatis.annotations.Lang;
import org.apache.ibatis.annotations.Many;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.One;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.TypeDiscriminator;
import org.apache.ibatis.cache.decorators.LruCache;
import org.apache.ibatis.cache.impl.PerpetualCache;
import org.apache.ibatis.scripting.xmltags.XMLLanguageDriver;
import org.apache.ibatis.type.EnumOrdinalTypeHandler;

import java.util.List;
import java.util.Map;

/**
 * 知识点：纯注解映射（{@code <mapper class="...">} 注册，<strong>不要</strong>再配同名 XML）。
 *
 * <p>覆盖：@Select / @Results / @Result / @ResultMap / @One / @Many / @MapKey /
 * @ConstructorArgs / @Arg / @TypeDiscriminator / @Case / @Lang / @CacheNamespace，
 * 以及注解里的 {@code <script>} 动态 SQL。</p>
 *
 * <p>坑：{@code @Results(id=...)} 定义的 resultMap 只在当前 namespace 内可见，
 * 跨 namespace 引用要写全名 {@code "com.jasper.mb.mapper.annotation.AnnotationMapper.xxx"}；
 * 注解版 {@code @One/@Many} 与 XML 的 {@code <association>/<collection>} 一样是「嵌套 select」，
 * 默认立即加载，需要 {@code fetchType=LAZY} + 全局 lazyLoadingEnabled 才懒加载。</p>
 */
@CacheNamespace(
        implementation = PerpetualCache.class,
        eviction = LruCache.class,
        flushInterval = 60_000L,
        size = 256,
        readWrite = false)
public interface AnnotationMapper {

    @Select("SELECT id, user_name, nick_name, state_cd, gender_cd, gender_no FROM mb_user WHERE id = #{id}")
    @Results(id = "annotationUserMap", value = {
            @Result(id = true, property = "id", column = "id"),
            @Result(property = "userName", column = "user_name"),
            @Result(property = "nickName", column = "nick_name"),
            @Result(property = "stateCd", column = "state_cd"),
            @Result(property = "genderCd", column = "gender_cd"),
            // 知识点：在 @Result 上局部指定 TypeHandler（枚举序号列 gender_no → Gender）
            @Result(property = "genderOrdinal", column = "gender_no",
                    typeHandler = EnumOrdinalTypeHandler.class)
    })
    User selectById(Long id);

    /** 知识点：@ResultMap 复用上面 @Results(id=...) 声明的映射。 */
    @Select("SELECT id, user_name, nick_name, state_cd, gender_cd, gender_no FROM mb_user ORDER BY id")
    @ResultMap("annotationUserMap")
    List<User> selectAll();

    /** 知识点：@Lang 显式指定语言驱动（默认本来就是 XMLLanguageDriver）。 */
    @Lang(XMLLanguageDriver.class)
    @Select("SELECT id, user_name, nick_name FROM mb_user WHERE id = #{id}")
    User selectByIdWithLang(Long id);

    /** 知识点：@ConstructorArgs + @Arg，映射到只有带参构造器的 UserBrief。 */
    @Select("SELECT id, user_name, nick_name FROM mb_user ORDER BY id")
    @ConstructorArgs({
            @Arg(id = true, column = "id", javaType = Long.class),
            @Arg(column = "user_name", javaType = String.class),
            @Arg(column = "nick_name", javaType = String.class)
    })
    List<UserBrief> selectBriefs();

    /** 知识点：注解里用 {@code <script>} 写动态 SQL；@MapKey 把 List 转成 Map&lt;id, 行&gt;。 */
    @Select("<script>"
            + "SELECT id, user_name, nick_name FROM mb_user "
            + "WHERE id IN <foreach collection='ids' item='i' open='(' separator=',' close=')'>#{i}</foreach>"
            + "</script>")
    @MapKey("id")
    Map<Long, Map<String, Object>> selectMapByIds(@Param("ids") List<Long> ids);

    // ===== 嵌套 select：@One / @Many =====

    @Select("SELECT id, user_name, dept_id FROM mb_user WHERE id = #{id}")
    @Results({
            @Result(id = true, property = "id", column = "id"),
            @Result(property = "userName", column = "user_name"),
            @Result(property = "dept", column = "dept_id", one = @One(select = "selectDeptById"))
    })
    User selectWithDept(Long id);

    @Select("SELECT id, dept_name, location, created_at FROM mb_dept WHERE id = #{id}")
    Dept selectDeptById(Long id);

    @Select("SELECT id, user_name FROM mb_user WHERE id = #{id}")
    @Results({
            @Result(id = true, property = "id", column = "id"),
            @Result(property = "userName", column = "user_name"),
            @Result(property = "roles", column = "id", many = @Many(select = "selectRolesByUserId"))
    })
    User selectWithRoles(Long id);

    @Select("SELECT r.id, r.role_name, r.role_key, r.remark FROM mb_role r "
            + "JOIN mb_user_role ur ON r.id = ur.role_id WHERE ur.user_id = #{userId}")
    List<Role> selectRolesByUserId(Long userId);

    /** 知识点：@TypeDiscriminator / @Case，kind=VIP 的行映射成 VipUser 子类。 */
    @Select("SELECT id, user_name, kind, opt_version AS vip_level FROM mb_user ORDER BY id")
    @TypeDiscriminator(column = "kind", javaType = String.class, cases = {
            @Case(value = "VIP", type = VipUser.class, results = {
                    @Result(id = true, property = "id", column = "id"),
                    @Result(property = "userName", column = "user_name"),
                    @Result(property = "vipLevel", column = "vip_level")
            })
    })
    List<User> selectByDiscriminator();
}
