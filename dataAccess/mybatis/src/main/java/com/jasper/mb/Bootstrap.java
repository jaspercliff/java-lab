package com.jasper.mb;

import java.io.IOException;
import java.io.Reader;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

import org.apache.ibatis.datasource.pooled.PooledDataSource;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.LocalCacheScope;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;

import com.jasper.mb.config.DbInitializer;
import com.jasper.mb.config.LabConfiguration;
import com.jasper.mb.mapper.annotation.AnnotationMapper;
import com.jasper.mb.mapper.provider.ProviderMapper;
import com.jasper.mb.mapper.scanned.ScannedMapper;
import com.jasper.mb.plugin.SqlCostPlugin;
import com.jasper.mb.typehandler.auto.UserStatusCodeHandler;

import jasper.database.LabDatabase;

/**
 * 生命周期对照：
 *
 * <pre>
 *   SqlSessionFactoryBuilder  → 解析 mybatis-config.xml / 编程式 Configuration（用完即丢）
 *        → Configuration       → 全局单例配置：settings / typeAlias / typeHandler / mapper / cache / 插件链
 *        → SqlSessionFactory   → 应用级单例，持有 Configuration
 *        → SqlSession          → 一次会话（一级缓存 + Executor + 事务），必须 close
 *        → MapperProxy         → getMapper() 返回的 JDK 动态代理，方法调用最终落到 MappedStatement
 * </pre>
 *
 * <p>设计要点：{@link #newFactory()} 每次都从 XML 重新 build，得到一份<strong>独立的 Configuration 与二级缓存</strong>。这样各测试可以随意改 setting（如
 * {@code localCacheScope} / {@code lazyLoadingEnabled}）而互不污染；要演示「二级缓存 跨 SqlSession」时，在同一个 factory 上开多个 session 即可。
 */
public final class Bootstrap {

    private Bootstrap() {}

    static {
        // 任何 demo / 测试启动前先把 PostgreSQL 演示库初始化好（全部 mb_ 前缀对象）
        DbInitializer.init();
    }

    /** 知识点：重置基准数据（幂等）。测试 @BeforeEach 调用，保证用例之间数据隔离。 */
    public static void resetDb() {
        DbInitializer.init();
    }

    /** 知识点：XML 方式构建 SqlSessionFactory（默认 environment）。 */
    public static SqlSessionFactory newFactory() {
        return newFactory(null);
    }

    /**
     * 知识点：build(reader, environmentId) 可以指定 environments 里的某个 environment， 用于演示 JDBC / MANAGED、POOLED / UNPOOLED 的差异；传
     * null 时用 default。
     */
    public static SqlSessionFactory newFactory(String environmentId) {
        try (Reader reader = Resources.getResourceAsReader("mybatis-config.xml")) {
            Properties properties = new Properties();
            properties.setProperty("jdbc.url", DbInitializer.URL);
            properties.setProperty("jdbc.username", DbInitializer.USER);
            properties.setProperty("jdbc.password", DbInitializer.PASSWORD);
            return new SqlSessionFactoryBuilder().build(reader, environmentId, properties);
        } catch (IOException e) {
            throw new IllegalStateException("读取 mybatis-config.xml 失败", e);
        }
    }

    /** 编程式 Configuration 构建 SqlSessionFactory，与 XML 方式对照（见 config/ProgrammaticConfiguration）。 */
    public static SqlSessionFactory programmaticFactory() {

        PooledDataSource dataSource =
                new PooledDataSource(
                        DbInitializer.DRIVER, DbInitializer.URL, DbInitializer.USER, DbInitializer.PASSWORD);

        Environment environment = new Environment("pg-programmatic", new JdbcTransactionFactory(), dataSource);

        // LabConfiguration 是 <setting name="configurationFactory"> 里声明的 Configuration 子类
        org.apache.ibatis.session.Configuration configuration = new LabConfiguration();
        configuration.setEnvironment(environment);

        // ===== settings（对照 mybatis-config.xml 的 <settings>） =====
        configuration.setMapUnderscoreToCamelCase(true);
        configuration.setCacheEnabled(true);
        configuration.setLocalCacheScope(LocalCacheScope.SESSION);
        configuration.setJdbcTypeForNull(org.apache.ibatis.type.JdbcType.OTHER);
        configuration.setDefaultStatementTimeout(30);
        configuration.setUseActualParamName(true);

        // ===== typeAliases / typeHandlers =====
        configuration.getTypeAliasRegistry().registerAliases("com.jasper.mb.entity");
        // 依据 @MappedTypes(UserStatus.class) 注册；等价于 <typeHandlers><package .../></typeHandlers>
        configuration.getTypeHandlerRegistry().register(UserStatusCodeHandler.class);

        // ===== plugins =====
        configuration.addInterceptor(new SqlCostPlugin());

        // ===== databaseIdProvider =====
        configuration.setDatabaseId("pg");

        // ===== mappers（只注册纯注解接口） =====
        configuration.addMapper(ScannedMapper.class);
        configuration.addMapper(AnnotationMapper.class);
        configuration.addMapper(ProviderMapper.class);

        return new SqlSessionFactoryBuilder().build(configuration);
    }

    /** 绕过 MyBatis 直接拿 JDBC 连接 */
    public static Connection openJdbc() throws SQLException {
        return LabDatabase.connect(DbInitializer.SCHEMA);
    }
}
