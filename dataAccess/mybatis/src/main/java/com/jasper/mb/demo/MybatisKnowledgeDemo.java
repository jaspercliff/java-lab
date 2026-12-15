package com.jasper.mb.demo;

import com.jasper.mb.Bootstrap;
import com.jasper.mb.dto.UserQuery;
import com.jasper.mb.entity.Gender;
import com.jasper.mb.entity.User;
import com.jasper.mb.entity.UserStatus;
import com.jasper.mb.mapper.CacheMapper;
import com.jasper.mb.mapper.UserMapper;
import com.jasper.mb.mapper.annotation.AnnotationCrudMapper;
import com.jasper.mb.mapper.annotation.AnnotationMapper;
import com.jasper.mb.mapper.provider.ProviderMapper;
import com.jasper.mb.mapper.scanned.ScannedMapper;
import com.jasper.mb.plugin.PluginTrace;
import com.jasper.mb.plugin.SqlCostPlugin;
import com.jasper.mb.plugin.StatementStagePlugin;
import com.jasper.mb.support.CollectingResultHandler;

import lombok.extern.slf4j.Slf4j;

import org.apache.ibatis.cursor.Cursor;
import org.apache.ibatis.session.ExecutorType;
import org.apache.ibatis.session.RowBounds;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;

import java.math.BigDecimal;
import java.util.Iterator;
import java.util.List;

@Slf4j
public final class MybatisKnowledgeDemo {

    private MybatisKnowledgeDemo() {}

    public static void main(String[] args) throws Exception {
        Bootstrap.resetDb();
        SqlSessionFactory factory = Bootstrap.newFactory();

        configuration(factory);
        crudAndKeys(factory);
        dynamicSql(factory);
        resultMapsAndTypeHandlers(factory);
        caches(factory);
        plugins(factory);
        executors(factory);
        annotationsProvidersAndVendor(factory);
        lazyLoading(factory);

        log.info("===== 全部知识点演示完成；详细断言见 ./gradlew :dataAccess:mybatis:test =====");
    }

    /** 1. 全局配置 / 注册中心 */
    private static void configuration(SqlSessionFactory factory) {
        var c = factory.getConfiguration();
        log.info(
                """
                [1] Configuration:
                env={}, databaseId={}, mappedStatements={}, mappers={}, caches={}, interceptors={}
                """,
                c.getEnvironment().getId(),
                c.getDatabaseId(),
                // 每个 Mapper XML 中的 SQL，或者注解方式定义的 SQL，最终都会形成对应的 MappedStatement
                c.getMappedStatementNames().size(),
                c.getMapperRegistry().getMappers().size(), // 所有mapper
                c.getCaches().size(),
                c.getInterceptors().size());
        log.info(
                """
                [1] settings:
                             二级缓存 cacheEnabled={},
                             下划线转驼峰    underscoreToCamel={},
                             一级缓存的生命周期  localCacheScope={},
                             执行器defaultExecutorType={}",
                """,
                c.isCacheEnabled(),
                c.isMapUnderscoreToCamelCase(),
                c.getLocalCacheScope(),
                c.getDefaultExecutorType()); // simple reuse batch
    }

    /** 2. CRUD / 主键策略 / 事务 */
    private static void crudAndKeys(SqlSessionFactory factory) {
        try (SqlSession session = factory.openSession()) {
            UserMapper mapper = session.getMapper(UserMapper.class);

            User generated = newUser("demo-generated");
            mapper.insert(generated);
            log.info("[2] useGeneratedKeys 回填 id={}", generated.getId());

            User sequenced = newUser("demo-select-key");
            mapper.insertWithSelectKey(sequenced);
            log.info("[2] selectKey(BEFORE)+nextval 回填 id={}", sequenced.getId());

            User patched = new User();
            patched.setId(generated.getId());
            patched.setEmail("demo@lab.com");
            mapper.updateSelective(patched);
            log.info("[2] <set> 动态更新后 email={}", mapper.selectById(generated.getId()).getEmail());

            mapper.deleteById(sequenced.getId());
            session.commit();
        }
    }

    /** 3. 动态 SQL */
    private static void dynamicSql(SqlSessionFactory factory) {
        try (SqlSession session = factory.openSession()) {
            UserMapper mapper = session.getMapper(UserMapper.class);
            UserQuery query = new UserQuery();
            query.setDeptIds(List.of(1L));
            query.setOrderBy("u.user_name DESC");
            log.info(
                    "[3] if/where/choose/foreach/bind/$ 查询结果={}",
                    mapper.selectByCondition(query).stream().map(User::getUserName).toList());
            UserQuery onlyActive = new UserQuery();
            onlyActive.setOnlyActive(true);
            // 数据库最后查出来是7 后面又插了俩条
            log.info("[3] choose(onlyActive)={} 条", mapper.selectByChoose(onlyActive).size());
            log.info("[3] foreach(IN)={} 条", mapper.selectByForeachIds(List.of(1L, 3L, 5L)).size());
            log.info("[3] <sql>/<include>/<property> 复用列片段: selectAll={} 条", mapper.selectAll().size());
        }
    }

    /** 4. resultMap 全标签 + TypeHandler */
    private static void resultMapsAndTypeHandlers(SqlSessionFactory factory) {
        try (SqlSession session = factory.openSession()) {
            UserMapper mapper = session.getMapper(UserMapper.class);
            User alice = mapper.selectDetailById(1L);
            log.info(
                    "[4] TypeHandler: nickName={} (trim), stateCd={} (枚举code), genderOrdinal={}"
                            + " (ordinal), tags={}, profile={}",
                    alice.getNickName(),
                    alice.getStateCd(),
                    alice.getGenderOrdinal(),
                    alice.getTags(),
                    alice.getProfile());
            log.info(
                    "[4] <constructor>: briefs={} 条，首条={}", mapper.selectBriefs().size(), mapper.selectBriefs().get(0));
            log.info(
                    "[4] <discriminator>: VIP 行数={}",
                    mapper.selectByDiscriminator().stream()
                            .filter(u -> u.getClass().getSimpleName().equals("VipUser"))
                            .count());
            log.info("[4] <collection>(JOIN): 用户1角色数={}", mapper.selectUserWithRoles(1L).get(0).getRoles().size());
            log.info(
                    "[4] <association>(columnPrefix): 用户1部门={}",
                    mapper.selectUserWithDept(1L).get(0).getDept().getDeptName());
            log.info("[4] GROUP BY 统计={}", mapper.selectDeptStats().size());
        }
    }

    /** 5. 一级 / 二级缓存与跨 namespace 脏读 */
    private static void caches(SqlSessionFactory factory) {
        StatementStagePlugin.reset();
        try (SqlSession session = factory.openSession()) {
            UserMapper mapper = session.getMapper(UserMapper.class);
            mapper.selectById(1L);
            mapper.selectById(1L);
            log.info("[5] 一级缓存：两次查询只 prepare {} 次", StatementStagePlugin.prepareCount());
        }

        try (SqlSession warm = factory.openSession()) {
            warm.getMapper(CacheMapper.class).selectUserWithRoles(1L);
            warm.commit();
        }
        try (SqlSession other = factory.openSession()) {
            other.getMapper(AnnotationCrudMapper.class).updateRoleName(1L, "演示用改名");
            other.commit();
        }
        StatementStagePlugin.reset();
        try (SqlSession stale = factory.openSession()) {
            var dto = stale.getMapper(CacheMapper.class).selectUserWithRoles(1L);
            log.info(
                    "[5] 二级缓存跨表脏读：角色名={}（数据库里已被改成『演示用改名』），prepare={}",
                    dto.getRoles().get(0).getRoleName(),
                    StatementStagePlugin.prepareCount());
        }
    }

    /** 6. 插件链 */
    private static void plugins(SqlSessionFactory factory) {
        PluginTrace.reset();
        SqlCostPlugin.reset();
        try (SqlSession session = factory.openSession()) {
            session.getMapper(UserMapper.class).selectById(1L);
        }
        log.info("[6] 插件链事件顺序={}", PluginTrace.snapshot());
        log.info("[6] BoundSql 日志={}", SqlCostPlugin.sqlLog().get(0));
    }

    /** 7. 执行器 / Cursor / ResultHandler / RowBounds / 批处理 */
    private static void executors(SqlSessionFactory factory) throws Exception {
        try (SqlSession session = factory.openSession();
                Cursor<User> cursor = session.getMapper(UserMapper.class).streamAll()) {
            int count = 0;
            for (Iterator<User> it = cursor.iterator(); it.hasNext(); ) {
                it.next();
                count++;
            }
            log.info("[7] Cursor 流式读取={} 行", count);
        }
        try (SqlSession session = factory.openSession()) {
            UserMapper mapper = session.getMapper(UserMapper.class);
            CollectingResultHandler<User> handler = new CollectingResultHandler<>();
            mapper.selectWithResultHandler(handler);
            log.info(
                    "[7] ResultHandler 收集={} 行；RowBounds(1,2)={} 行",
                    handler.size(),
                    mapper.selectWithRowBounds(new RowBounds(1, 2)).size());
        }
        try (SqlSession session = factory.openSession(ExecutorType.BATCH)) {
            UserMapper mapper = session.getMapper(UserMapper.class);
            mapper.insert(newUser("demo-batch-1"));
            mapper.insert(newUser("demo-batch-2"));
            // 将当前 Executor 中积累的 SQL 操作刷新并执行
            log.info("[7] BATCH flushStatements 批次数={}", session.flushStatements().size());
            session.commit();
        }
    }

    /** 8. 注解 / Provider / 包扫描 / 编程式配置 / databaseId / PG 过程 */
    private static void annotationsProvidersAndVendor(SqlSessionFactory factory) {
        try (SqlSession session = factory.openSession()) {
            log.info(
                    "[8] 注解 @One: 部门={}",
                    session.getMapper(AnnotationMapper.class).selectWithDept(1L).getDept().getDeptName());
            log.info(
                    "[8] 注解 @Many: 角色数={}",
                    session.getMapper(AnnotationMapper.class).selectWithRoles(1L).getRoles().size());
            log.info(
                    "[8] Provider(SQL 构建器) 查询={} 条",
                    session.getMapper(ProviderMapper.class).selectByCondition(new UserQuery()).size());
            log.info("[8] <package> 扫描注册: countUsers={}", session.getMapper(ScannedMapper.class).countUsers());

            var vendor = session.getMapper(com.jasper.mb.mapper.VendorMapper.class);
            log.info("[8] databaseId=pg 的 version()={}", vendor.selectVersionPg().substring(0, 20));
            log.info("[8] PG FUNCTION 结果集={} 行", vendor.selectFromPgFunction().size());

            var userMapper = session.getMapper(UserMapper.class);
            userMapper.callBumpSalary(1L, new BigDecimal("1.00"));
            session.commit();
            log.info("[8] CALLABLE 调 PROCEDURE 后 salary={}", userMapper.selectById(1L).getSalary());
        }
        try (SqlSession programmatic = Bootstrap.programmaticFactory().openSession()) {
            log.info(
                    "[8] 编程式 Configuration（无 XML）: countUsers={}",
                    programmatic.getMapper(ScannedMapper.class).countUsers());
        }
    }

    /** 9. 延迟加载 */
    private static void lazyLoading(SqlSessionFactory factory) {
        factory.getConfiguration().setLazyLoadingEnabled(true);
        StatementStagePlugin.reset();
        try (SqlSession session = factory.openSession()) {
            var dto = session.getMapper(UserMapper.class).selectUserWithDept(1L).get(0);
            int before = StatementStagePlugin.prepareCount();
            int roles = dto.getRoles().size();
            log.info(
                    "[9] fetchType=lazy: 访问 roles 前 prepare={}，访问后 prepare={}，roles={}",
                    before,
                    StatementStagePlugin.prepareCount(),
                    roles);
        }
    }

    private static User newUser(String name) {
        User user = new User();
        user.setUserName(name);
        user.setPwd("p");
        user.setNickName(name);
        user.setStateCd(UserStatus.ACTIVE);
        user.setGenderCd(Gender.MALE);
        user.setSalary(BigDecimal.ONE);
        return user;
    }
}
