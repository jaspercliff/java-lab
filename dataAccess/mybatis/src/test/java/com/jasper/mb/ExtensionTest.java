package com.jasper.mb;

import com.jasper.mb.dto.UserBrief;
import com.jasper.mb.dto.UserQuery;
import com.jasper.mb.entity.Gender;
import com.jasper.mb.entity.User;
import com.jasper.mb.entity.UserStatus;
import com.jasper.mb.entity.VipUser;
import com.jasper.mb.mapper.UserMapper;
import com.jasper.mb.mapper.annotation.AnnotationCrudMapper;
import com.jasper.mb.mapper.annotation.AnnotationMapper;
import com.jasper.mb.mapper.provider.ProviderMapper;
import com.jasper.mb.mapper.scanned.ScannedMapper;
import com.jasper.mb.plugin.PluginTrace;
import com.jasper.mb.plugin.SqlCostPlugin;
import com.jasper.mb.plugin.StatementStagePlugin;
import com.jasper.mb.support.LabObjectFactory;
import com.jasper.mb.support.LabObjectWrapperFactory;
import com.jasper.mb.support.LabReflectorFactory;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 知识点：插件链与四大对象、对象层扩展点、编程式 Configuration、
 * 注解映射全家桶、@XxxProvider、包扫描注册、@CacheNamespace / @CacheNamespaceRef。
 */
class ExtensionTest {

    @BeforeEach
    void reset() {
        Bootstrap.resetDb();
        PluginTrace.reset();
        SqlCostPlugin.reset();
        StatementStagePlugin.reset();
        LabObjectFactory.reset();
        LabObjectWrapperFactory.reset();
        LabReflectorFactory.reset();
    }

    @Test
    void pluginChainOrderAndStageCounts() {
        SqlSessionFactory factory = Bootstrap.newFactory();
        try (SqlSession session = factory.openSession()) {
            assertThat(session.getMapper(UserMapper.class).selectById(1L).getUserName()).isEqualTo("alice");
        }

        // <plugins> 里 StatementStagePlugin 后配置 → 包在最外层 → before 先执行
        List<String> events = PluginTrace.snapshot();
        assertThat(events.get(0)).isEqualTo("StatementStagePlugin:before:query");
        assertThat(events).contains("SqlCostPlugin:before:query", "SqlCostPlugin:after:query");
        assertThat(events.get(events.size() - 1)).isEqualTo("StatementStagePlugin:after:query");

        assertThat(SqlCostPlugin.queryCount()).isEqualTo(1);
        assertThat(SqlCostPlugin.sqlLog()).anyMatch(line -> line.contains("SELECT"));
        assertThat(StatementStagePlugin.prepareCount()).isEqualTo(1);
        assertThat(StatementStagePlugin.resultSetCount()).isEqualTo(1);
    }

    @Test
    void objectFactoryWrapperFactoryAndReflectorFactory() {
        SqlSessionFactory factory = Bootstrap.newFactory();
        Configuration configuration = factory.getConfiguration();

        assertThat(configuration.getObjectFactory()).isInstanceOf(LabObjectFactory.class);
        assertThat(((LabObjectFactory) configuration.getObjectFactory()).getTag())
                .isEqualTo("lab-object-factory");
        assertThat(configuration.getObjectWrapperFactory()).isInstanceOf(LabObjectWrapperFactory.class);
        assertThat(configuration.getReflectorFactory()).isInstanceOf(LabReflectorFactory.class);

        try (SqlSession session = factory.openSession()) {
            session.getMapper(UserMapper.class).selectById(1L);
            session.getMapper(UserMapper.class).selectBriefs();
        }
        assertThat(LabObjectFactory.createCount()).isPositive();
        assertThat(LabObjectWrapperFactory.checkCount()).isPositive();
        assertThat(LabReflectorFactory.findCount()).isPositive();
    }

    @Test
    void programmaticConfigurationWithoutXml() {
        SqlSessionFactory factory = Bootstrap.programmaticFactory();
        assertThat(factory.getConfiguration().getDatabaseId()).isEqualTo("pg");
        assertThat(factory.getConfiguration().getEnvironment().getId()).isEqualTo("pg-programmatic");

        try (SqlSession session = factory.openSession()) {
            assertThat(session.getMapper(ScannedMapper.class).countUsers()).isEqualTo(6);
            assertThat(session.getMapper(ScannedMapper.class).currentDatabase()).isEqualTo("java_lab");
            assertThat(session.getMapper(AnnotationMapper.class).selectById(1L).getUserName())
                    .isEqualTo("alice");
            assertThat(session.getMapper(ProviderMapper.class).countAll()).isEqualTo(6);
        }
    }

    @Test
    void annotationMappings() {
        SqlSessionFactory factory = Bootstrap.newFactory();
        try (SqlSession session = factory.openSession()) {
            AnnotationMapper mapper = session.getMapper(AnnotationMapper.class);

            User alice = mapper.selectById(1L);
            assertThat(alice.getStateCd()).isEqualTo(UserStatus.ACTIVE);
            assertThat(alice.getGenderCd()).isEqualTo(Gender.FEMALE);
            assertThat(alice.getGenderOrdinal()).isEqualTo(Gender.FEMALE);

            assertThat(mapper.selectAll()).hasSize(6);                    // @ResultMap 复用
            assertThat(mapper.selectByIdWithLang(1L)).isNotNull();       // @Lang
            List<UserBrief> briefs = mapper.selectBriefs();              // @ConstructorArgs
            assertThat(briefs).hasSize(6);
            assertThat(briefs.get(0).getId()).isEqualTo(1L);

            Map<Long, Map<String, Object>> asMap = mapper.selectMapByIds(List.of(1L, 2L));
            assertThat(asMap).containsKeys(1L, 2L);                     // @MapKey + <script>/foreach

            assertThat(mapper.selectWithDept(1L).getDept().getDeptName())
                    .isEqualTo("研发中心");                                // @One
            assertThat(mapper.selectWithRoles(1L).getRoles()).hasSize(2);// @Many
            assertThat(mapper.selectByDiscriminator())
                    .anyMatch(u -> u instanceof VipUser);                 // @TypeDiscriminator/@Case
        }

        // @CacheNamespace + @CacheNamespaceRef 共享缓存
        Configuration configuration = factory.getConfiguration();
        assertThat(configuration.getCache("com.jasper.mb.mapper.annotation.AnnotationMapper")).isNotNull();
        assertThat(configuration.getMappedStatement(
                "com.jasper.mb.mapper.annotation.AnnotationCrudMapper.updateNickName").getCache())
                .isSameAs(configuration.getCache("com.jasper.mb.mapper.annotation.AnnotationMapper"));
    }

    @Test
    void annotationCrudAndOptions() {
        try (SqlSession session = Bootstrap.newFactory().openSession()) {
            AnnotationCrudMapper mapper = session.getMapper(AnnotationCrudMapper.class);

            User byOptions = new User();
            byOptions.setUserName("anno-options");
            byOptions.setPwd("p");
            byOptions.setStateCd(UserStatus.ACTIVE);
            assertThat(mapper.insertWithOptions(byOptions)).isEqualTo(1);
            assertThat(byOptions.getId()).isNotNull();

            User bySelectKey = new User();
            bySelectKey.setUserName("anno-select-key");
            bySelectKey.setPwd("p");
            bySelectKey.setStateCd(UserStatus.ACTIVE);
            assertThat(mapper.insertWithSelectKey(bySelectKey)).isEqualTo(1);
            assertThat(bySelectKey.getId()).isGreaterThanOrEqualTo(5000L);

            assertThat(mapper.updateNickName(1L, "anno")).isEqualTo(1);
            assertThat(mapper.updateRoleName(1L, "运维管理员")).isEqualTo(1);
            assertThat(mapper.deleteById(byOptions.getId())).isEqualTo(1);
            session.commit();
        }
    }

    @Test
    void providerSqlBuilder() {
        try (SqlSession session = Bootstrap.newFactory().openSession()) {
            ProviderMapper mapper = session.getMapper(ProviderMapper.class);

            UserQuery byName = new UserQuery();
            byName.setUserName("alice");
            assertThat(mapper.selectByCondition(byName))
                    .extracting(User::getUserName).containsExactly("alice");

            UserQuery active = new UserQuery();
            active.setStateCd("A");
            assertThat(mapper.selectByScript(active)).hasSize(4); // Provider 返回 <script>
            assertThat(mapper.countAll()).isEqualTo(6);

            User user = new User();
            user.setUserName("provider");
            user.setPwd("p");
            user.setStateCd(UserStatus.ACTIVE);
            assertThat(mapper.insert(user)).isEqualTo(1);
            assertThat(user.getId()).isNotNull();

            assertThat(mapper.updateNickName(1L, "provider")).isEqualTo(1);
            assertThat(mapper.deleteById(user.getId())).isEqualTo(1);
            session.commit();
        }
    }
}
