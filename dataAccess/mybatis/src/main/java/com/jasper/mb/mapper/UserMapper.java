package com.jasper.mb.mapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.cursor.Cursor;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;

import com.jasper.mb.dto.DeptStatDTO;
import com.jasper.mb.dto.UserBrief;
import com.jasper.mb.dto.UserDeptDTO;
import com.jasper.mb.dto.UserQuery;
import com.jasper.mb.dto.UserWithRolesDTO;
import com.jasper.mb.entity.User;

/**
 * XML 型 Mapper 接口（namespace = 本接口全名，对应 mapper/UserMapper.xml）。
 *
 * <p>接口本身不含任何 SQL，全部能力都在 XML 里：resultMap 全标签、动态 SQL 全标签、 主键生成、批处理、Cursor、ResultHandler、RowBounds、TypeHandler 局部指定、
 * {@code statementType="CALLABLE"} 调用 PG 存储过程等。
 *
 * <p>约定：单参数可不写 @Param（MyBatis 会把整个对象交给 ParamNameResolver）， 但只要出现两个及以上参数，或需要在 XML 里用 {@code #{u.xxx}} 这样的名字，
 * 就必须写 @Param，否则会拿到 param1/param2 或 arg0/arg1。
 */
public interface UserMapper {

    // ===== 查询：resultType 自动映射 / resultMap 显式映射 =====

    List<User> selectAll();

    /** resultType + 自动映射（mapUnderscoreToCamelCase），UserStatus 走全局自定义 handler。 */
    User selectById(Long id);

    /** 完整 resultMap（含 TypeHandler、EnumOrdinalTypeHandler、嵌套对象）。 */
    User selectDetailById(Long id);

    /** {@code <constructor>/<idArg>/<arg>} 构造器映射。 */
    List<UserBrief> selectBriefs();

    /** {@code <discriminator>/<case>}，kind=VIP 的行会变成 VipUser 实例。 */
    List<User> selectByDiscriminator();

    // ===== 动态 SQL =====

    /** if / where / trim / bind / foreach / ${} 动态排序 / OGNL 字符串比较坑。 */
    List<User> selectByCondition(UserQuery query);

    /** choose / when / otherwise。 */
    List<User> selectByChoose(UserQuery query);

    /** foreach 做 IN 查询（List / array / Map 三种 collection 写法见 XML）。 */
    List<User> selectByForeachIds(@Param("ids") List<Long> ids);

    /** ${} 直接拼接（只能用于白名单列名，绝不拼用户输入）。 */
    List<User> selectByRawOrder(@Param("orderBy") String orderBy);

    // ===== 关联映射与统计 =====

    /** 多表 JOIN + {@code <collection>} 嵌套结果，一次 SQL 解决 1:N。 */
    List<UserWithRolesDTO> selectUserWithRoles(@Param("userId") Long userId);

    /** {@code <association>} 嵌套结果 + {@code <collection>} 嵌套 select（N+1 / 延迟加载）。 */
    List<UserDeptDTO> selectUserWithDept(@Param("userId") Long userId);

    /** GROUP BY 聚合 + resultType 别名映射。 */
    List<DeptStatDTO> selectDeptStats();

    /** resultType="map"，列名即 Map 的 key。 */
    Map<String, Object> selectUserAsMap(@Param("id") Long id);

    /** 调用 PG 函数 mb_active_users() 拿结果集（SQL 不在 Mapper 里也能完整映射）。 */
    List<User> selectActiveUsersFromFunction();

    // ===== 执行器 / 结果处理 =====

    /** RowBounds 逻辑分页（MyBatis 取回全部结果后在内存截取，不是物理分页）。 */
    List<User> selectWithRowBounds(RowBounds rowBounds);

    /** Cursor 流式查询，必须在 SqlSession 关闭前消费完。 */
    Cursor<User> streamAll();

    /** 自定义 ResultHandler 逐行处理，不构造 List；safeResultHandlerEnabled=true 时绕过缓存。 */
    void selectWithResultHandler(ResultHandler<User> handler);

    int countAll();

    // ===== 写入 / 主键策略 =====

    /** useGeneratedKeys + keyProperty 回填自增主键（PG identity）。 */
    int insert(User user);

    /** {@code <trim>} 拼可选列 + useGeneratedKeys。 */
    int insertSelective(User user);

    /** {@code <selectKey order="BEFORE">} 用序列 nextval 预先取号。 */

    // -- selectKey / @SelectKey 用的序列（BEFORE 取号，演示与自增回填两条路径）
    // CREATE SEQUENCE IF NOT EXISTS mb_user_seq START WITH 5000 INCREMENT BY 1
    int insertWithSelectKey(User user);

    /** 多参数 @Param 时，keyProperty 必须写成 {@code u.id} 这种带前缀的形式。 */
    int insertWithParam(@Param("u") User user);

    /** Map 传参，#{mapKey} 直接取 Map 的 key。 */
    int insertWithMap(Map<String, Object> map);

    /** foreach 批量插入（多 VALUES），配合 ExecutorType.BATCH 是另一条路径。 */
    int batchInsert(@Param("users") List<User> users);

    /** {@code <set>} 动态更新，自动去掉末尾逗号。 */
    int updateSelective(User user);

    int updateNickName(@Param("id") Long id, @Param("nickName") String nickName);

    /** 在 #{...} 上指定加解密 TypeHandler 写入。 */
    int updateSecret(@Param("id") Long id, @Param("secret") String secret);

    /** 在 #{...} 上指定 JSON TypeHandler 写入：List&lt;String&gt; → JSON 数组文本。 */
    int updateTags(@Param("id") Long id, @Param("tags") List<String> tags);

    /** 在 #{...} 上指定 JSON TypeHandler 写入：Map → JSON 对象文本。 */
    int updateProfile(@Param("id") Long id, @Param("profile") Map<String, Object> profile);

    int deleteById(Long id);

    int deleteByIds(@Param("ids") List<Long> ids);

    /** 1 {@code statementType="CALLABLE"}，用 #{...,mode=IN} 调 PG PROCEDURE。 */
    int callBumpSalary(@Param("id") Long id, @Param("delta") BigDecimal delta);
}
