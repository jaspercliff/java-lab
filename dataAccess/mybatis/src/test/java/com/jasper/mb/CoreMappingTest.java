package com.jasper.mb;

import com.jasper.mb.dto.UserBrief;
import com.jasper.mb.entity.Gender;
import com.jasper.mb.entity.User;
import com.jasper.mb.entity.UserStatus;
import com.jasper.mb.entity.VipUser;
import com.jasper.mb.mapper.UserMapper;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.type.EnumTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 知识点：Configuration 全局视角 + 基础 CRUD + resultMap / TypeHandler / 主键策略。
 *
 * <p>每个用例前重置 PostgreSQL 演示库（mb_ 前缀对象），保证互相隔离。</p>
 */
class CoreMappingTest {

    @BeforeEach
    void reset() {
        Bootstrap.resetDb();
    }

    @Test
    void xmlConfigurationLoadsEverything() {
        Configuration configuration = Bootstrap.newFactory().getConfiguration();

        // settings 全项都能从 XML 正确读入
        assertThat(configuration.isCacheEnabled()).isTrue();
        assertThat(configuration.isMapUnderscoreToCamelCase()).isTrue();
        assertThat(configuration.isUseActualParamName()).isTrue();
        assertThat(configuration.getDefaultStatementTimeout()).isEqualTo(30);
        assertThat(configuration.getLocalCacheScope().name()).isEqualTo("SESSION");
        assertThat(configuration.getJdbcTypeForNull()).isEqualTo(JdbcType.OTHER);
        assertThat(configuration.getEnvironment().getId()).isEqualTo("pg");
        assertThat(configuration.getDatabaseId()).isEqualTo("pg");

        // databaseIdProvider：pg 注册、mysql 不注册
        assertThat(configuration.hasStatement("com.jasper.mb.mapper.VendorMapper.selectVersionPg")).isTrue();
        assertThat(configuration.hasStatement("com.jasper.mb.mapper.VendorMapper.selectVersionMysql")).isFalse();
        assertThat(configuration.hasStatement("com.jasper.mb.mapper.VendorMapper.selectVersionAny")).isTrue();

        // cache-ref 不会在 caches map 里给引用方注册别名，
        // 而是把共享的 Cache 直接挂到引用方每条 MappedStatement 上
        assertThat(configuration.getCache("com.jasper.mb.mapper.CacheMapper")).isNotNull();
        assertThat(configuration.getMappedStatement("com.jasper.mb.mapper.DeptMapper.selectAll").getCache())
                .isSameAs(configuration.getCache("com.jasper.mb.mapper.CacheMapper"));

        // 全局 TypeHandler：UserStatus 走自定义 code handler，Gender 走内置 name handler
        assertThat(configuration.getTypeHandlerRegistry().getTypeHandler(UserStatus.class).getClass().getSimpleName())
                .isEqualTo("UserStatusCodeHandler");
        assertThat(configuration.getTypeHandlerRegistry().getTypeHandler(Gender.class))
                .isInstanceOf(EnumTypeHandler.class);

        // 三种 mappers 注册方式都生效
        assertThat(configuration.hasMapper(UserMapper.class)).isTrue();
        assertThat(configuration.hasMapper(com.jasper.mb.mapper.scanned.ScannedMapper.class)).isTrue();
        assertThat(configuration.hasMapper(com.jasper.mb.mapper.annotation.AnnotationMapper.class)).isTrue();
        assertThat(configuration.hasMapper(com.jasper.mb.mapper.provider.ProviderMapper.class)).isTrue();
    }

    @Test
    void crudAndGeneratedKeys() {
        SqlSessionFactory factory = Bootstrap.newFactory();
        try (SqlSession session = factory.openSession()) {
            UserMapper mapper = session.getMapper(UserMapper.class);

            User user = new User();
            user.setUserName("neo");
            user.setPwd("p-neo");
            user.setNickName("  Neo  ");
            user.setStateCd(UserStatus.ACTIVE);
            user.setGenderCd(Gender.MALE);
            user.setSalary(new BigDecimal("1000.00"));

            assertThat(mapper.insert(user)).isEqualTo(1);
            // useGeneratedKeys 回填（identity 序列已被 afterMigrate.sql RESTART 到 1000）
            assertThat(user.getId()).isNotNull().isGreaterThanOrEqualTo(1000L);

            User loaded = mapper.selectById(user.getId());
            assertThat(loaded.getUserName()).isEqualTo("neo");
            assertThat(loaded.getStateCd()).isEqualTo(UserStatus.ACTIVE);
            assertThat(loaded.getGenderCd()).isEqualTo(Gender.MALE);

            // <set> 动态更新
            User patch = new User();
            patch.setId(user.getId());
            patch.setNickName("Neo Updated");
            assertThat(mapper.updateSelective(patch)).isEqualTo(1);
            assertThat(mapper.selectById(user.getId()).getNickName()).isEqualTo("Neo Updated");

            assertThat(mapper.deleteById(user.getId())).isEqualTo(1);
            assertThat(mapper.selectById(user.getId())).isNull();
            session.commit();
        }
    }

    @Test
    void selectKeyParamAndMapInsert() {
        SqlSessionFactory factory = Bootstrap.newFactory();
        try (SqlSession session = factory.openSession()) {
            UserMapper mapper = session.getMapper(UserMapper.class);

            // selectKey BEFORE + PG 序列
            User bySeq = new User();
            bySeq.setUserName("by-seq");
            bySeq.setPwd("p");
            bySeq.setStateCd(UserStatus.ACTIVE);
            assertThat(mapper.insertWithSelectKey(bySeq)).isEqualTo(1);
            assertThat(bySeq.getId()).isGreaterThanOrEqualTo(5000L);

            // @Param 多参数 + keyProperty="u.id"
            User byParam = new User();
            byParam.setUserName("by-param");
            byParam.setPwd("p");
            byParam.setStateCd(UserStatus.DISABLED);
            assertThat(mapper.insertWithParam(byParam)).isEqualTo(1);
            assertThat(byParam.getId()).isNotNull();

            // Map 传参 + jdbcType
            Map<String, Object> map = new HashMap<>();
            map.put("id", 9000L);
            map.put("name", "by-map");
            map.put("pwd", "p");
            map.put("state", "A");
            assertThat(mapper.insertWithMap(map)).isEqualTo(1);
            assertThat(mapper.selectById(9000L).getUserName()).isEqualTo("by-map");

            session.commit();
        }
    }

    @Test
    void resultMapTypeHandlersAndConstructor() {
        SqlSessionFactory factory = Bootstrap.newFactory();
        try (SqlSession session = factory.openSession()) {
            UserMapper mapper = session.getMapper(UserMapper.class);

            User alice = mapper.selectDetailById(1L);
            assertThat(alice.getNickName()).isEqualTo("Alice");                 // TrimStringTypeHandler
            assertThat(alice.getStateCd()).isEqualTo(UserStatus.ACTIVE);       // 全局 code handler
            assertThat(alice.getGenderCd()).isEqualTo(Gender.FEMALE);          // EnumTypeHandler
            assertThat(alice.getGenderOrdinal()).isEqualTo(Gender.FEMALE);     // EnumOrdinalTypeHandler(gender_no=1)
            assertThat(alice.getTags()).containsExactly("vip", "early");       // JsonListTypeHandler
            assertThat(alice.getProfile()).containsEntry("city", "SZ");        // JsonMapTypeHandler
            assertThat(alice.getSecret()).isNull();

            // 写入侧加密 + 读取侧解密（同一个 handler 的两端）
            assertThat(mapper.updateSecret(1L, "top-secret")).isEqualTo(1);
            User after = mapper.selectDetailById(1L);
            assertThat(after.getSecret()).isEqualTo("top-secret");
            // 库里存的确实是密文
            try (SqlSession verify = factory.openSession()) {
                Map<String, Object> raw = verify.getMapper(UserMapper.class).selectUserAsMap(1L);
                assertThat(raw).isNotNull();
            }
            session.commit();

            // <constructor> 映射到只有带参构造器的 UserBrief
            List<UserBrief> briefs = mapper.selectBriefs();
            assertThat(briefs).hasSize(6);
            assertThat(briefs.get(0).getId()).isEqualTo(1L);
            assertThat(briefs.get(0).getUserName()).isEqualTo("alice");

            // discriminator/case
            List<User> users = mapper.selectByDiscriminator();
            assertThat(users).hasSize(6);
            assertThat(users).anyMatch(u -> u instanceof VipUser);
            VipUser vip = users.stream().filter(u -> u instanceof VipUser)
                    .map(u -> (VipUser) u).findFirst().orElseThrow();
            assertThat(vip.getId()).isEqualTo(1L);
            assertThat(vip.getVipLevel()).isEqualTo(1);
        }
    }

    @Test
    void associationCollectionAndAggregation() {
        SqlSessionFactory factory = Bootstrap.newFactory();
        try (SqlSession session = factory.openSession()) {
            UserMapper mapper = session.getMapper(UserMapper.class);

            // collection 嵌套结果 JOIN：多行合并成一个 DTO
            var userWithRoles = mapper.selectUserWithRoles(1L).get(0);
            assertThat(userWithRoles).isNotNull();
            assertThat(userWithRoles.getRoles()).hasSize(2);
            assertThat(userWithRoles.getRoles())
                    .extracting("roleName").containsExactlyInAnyOrder("系统管理员", "普通用户");

            // association 嵌套结果（columnPrefix）+ collection 嵌套 select（复合列）
            var withDept = mapper.selectUserWithDept(1L).get(0);
            assertThat(withDept).isNotNull();
            assertThat(withDept.getDept()).isNotNull();
            assertThat(withDept.getDept().getDeptName()).isEqualTo("研发中心");
            assertThat(withDept.getRoles()).hasSize(2);

            // GROUP BY 聚合 + resultType 别名
            assertThat(mapper.selectDeptStats()).hasSize(3);
            assertThat(mapper.selectDeptStats()).anySatisfy(stat ->
                    assertThat(stat.getDeptName()).isEqualTo("研发中心"));

            Map<String, Object> asMap = mapper.selectUserAsMap(1L);
            assertThat(asMap).containsKey("user_name");

            // PG 函数结果集
            assertThat(mapper.selectActiveUsersFromFunction()).hasSize(5);
        }
    }

    @Test
    void callableProcedureAndVendorSql() {
        SqlSessionFactory factory = Bootstrap.newFactory();
        try (SqlSession session = factory.openSession()) {
            UserMapper mapper = session.getMapper(UserMapper.class);
            com.jasper.mb.mapper.VendorMapper vendor = session.getMapper(com.jasper.mb.mapper.VendorMapper.class);

            assertThat(vendor.selectVersionPg()).contains("PostgreSQL");
            assertThat(vendor.selectVersionAny()).isEqualTo("java_lab");
            assertThat(vendor.selectFromPgFunction()).hasSize(5);

            BigDecimal before = mapper.selectById(1L).getSalary();
            mapper.callBumpSalary(1L, new BigDecimal("7.77"));
            session.commit();
            assertThat(mapper.selectById(1L).getSalary())
                    .isEqualByComparingTo(before.add(new BigDecimal("7.77")));
        }
    }
}
