package com.jasper.mb;

import com.jasper.mb.cache.LruTimedCache;
import com.jasper.mb.mapper.CacheMapper;
import com.jasper.mb.mapper.UserMapper;
import com.jasper.mb.mapper.annotation.AnnotationCrudMapper;
import com.jasper.mb.plugin.PluginTrace;
import com.jasper.mb.plugin.SqlCostPlugin;
import com.jasper.mb.plugin.StatementStagePlugin;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.LocalCacheScope;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 知识点：一级缓存（SqlSession 级）/ 二级缓存（namespace 级）/ 自定义 Cache /
 * cache-ref / 跨表脏读 / localCacheScope / useCache / flushCache。
 *
 * <p>判断「是否真的查库」用 {@link StatementStagePlugin#prepareCount()}：命中任一缓存时
 * {@code StatementHandler.prepare} 都不会被调用。而 {@link SqlCostPlugin#queryCount()} 统计的是
 * 最外层 Executor.query，二级缓存命中时它<strong>仍会 +1</strong>（插件包在 CachingExecutor 外面）。</p>
 */
class CacheTest {

    @BeforeEach
    void reset() {
        Bootstrap.resetDb();
        PluginTrace.reset();
        SqlCostPlugin.reset();
        StatementStagePlugin.reset();
        LruTimedCache.reset();
    }

    @Test
    void firstLevelCacheHitAndInvalidation() {
        try (SqlSession session = Bootstrap.newFactory().openSession()) {
            UserMapper mapper = session.getMapper(UserMapper.class);

            mapper.selectById(1L);
            assertThat(StatementStagePlugin.prepareCount()).isEqualTo(1);
            assertThat(SqlCostPlugin.queryCount()).isEqualTo(1);

            // 同 session 同一条语句 + 同一参数 → 命中一级缓存，不再 prepare
            mapper.selectById(1L);
            assertThat(StatementStagePlugin.prepareCount()).isEqualTo(1);
            assertThat(SqlCostPlugin.queryCount()).isEqualTo(2);

            // 中间任意 insert/update/delete 会清空一级缓存
            mapper.updateNickName(2L, "changed");
            mapper.selectById(1L);
            assertThat(StatementStagePlugin.prepareCount()).isGreaterThan(1);

            // session.clearCache() 显式清空
            int before = StatementStagePlugin.prepareCount();
            mapper.selectById(1L);
            assertThat(StatementStagePlugin.prepareCount()).isEqualTo(before);
            session.clearCache();
            mapper.selectById(1L);
            assertThat(StatementStagePlugin.prepareCount()).isEqualTo(before + 1);
        }
    }

    @Test
    void statementScopeDisablesFirstLevelCache() {
        SqlSessionFactory factory = Bootstrap.newFactory();
        factory.getConfiguration().setLocalCacheScope(LocalCacheScope.STATEMENT);
        try (SqlSession session = factory.openSession()) {
            UserMapper mapper = session.getMapper(UserMapper.class);
            mapper.selectById(1L);
            mapper.selectById(1L);
            assertThat(StatementStagePlugin.prepareCount()).isEqualTo(2);
        }
    }

    @Test
    void secondLevelCacheAcrossSessionsAndCustomCache() {
        SqlSessionFactory factory = Bootstrap.newFactory();

        // 第一次查询 + commit：TransactionalCacheManager 在提交时才把结果刷进 Cache
        try (SqlSession session1 = factory.openSession()) {
            assertThat(session1.getMapper(CacheMapper.class).selectUserWithRoles(1L).getRoles()).hasSize(2);
            session1.commit();
        }
        assertThat(LruTimedCache.putCount()).isPositive();

        int prepareBefore = StatementStagePlugin.prepareCount();
        int queryBefore = SqlCostPlugin.queryCount();
        try (SqlSession session2 = factory.openSession()) {
            assertThat(session2.getMapper(CacheMapper.class).selectUserWithRoles(1L).getRoles()).hasSize(2);
        }
        // 命中二级缓存：没查库（prepare 不变），但外层 Executor.query 仍被插件拦截
        assertThat(StatementStagePlugin.prepareCount()).isEqualTo(prepareBefore);
        assertThat(SqlCostPlugin.queryCount()).isEqualTo(queryBefore + 1);
        assertThat(LruTimedCache.hitCount()).isPositive();

        // useCache=false 的语句不会写二级缓存
        int putBefore = LruTimedCache.putCount();
        try (SqlSession session3 = factory.openSession()) {
            session3.getMapper(com.jasper.mb.mapper.DeptMapper.class).selectAll();
            session3.commit();
        }
        assertThat(LruTimedCache.putCount()).isEqualTo(putBefore);
    }

    @Test
    void crossNamespaceUpdateCausesDirtyRead() {
        SqlSessionFactory factory = Bootstrap.newFactory();

        try (SqlSession warmUp = factory.openSession()) {
            assertThat(warmUp.getMapper(CacheMapper.class).selectUserWithRoles(1L).getRoles()).hasSize(2);
            warmUp.commit();
        }

        // 别的 namespace 改 mb_role：CacheMapper 的缓存感知不到
        try (SqlSession other = factory.openSession()) {
            assertThat(other.getMapper(AnnotationCrudMapper.class)
                    .updateRoleName(1L, "被别处改名")).isEqualTo(1);
            other.commit();
        }

        try (SqlSession stale = factory.openSession()) {
            var dto = stale.getMapper(CacheMapper.class).selectUserWithRoles(1L);
            assertThat(dto.getRoles()).noneMatch(r -> "被别处改名".equals(r.getRoleName()));
        }

        // 同 namespace 的写操作 flushCache=true → 清空整块缓存，下一次查询读新值
        try (SqlSession invalidator = factory.openSession()) {
            assertThat(invalidator.getMapper(CacheMapper.class)
                    .updateRoleNameInCacheNamespace(1L, "同namespace改名")).isEqualTo(1);
            invalidator.commit();
        }
        try (SqlSession fresh = factory.openSession()) {
            var dto = fresh.getMapper(CacheMapper.class).selectUserWithRoles(1L);
            assertThat(dto.getRoles()).anyMatch(r -> "同namespace改名".equals(r.getRoleName()));
        }
    }

    @Test
    void cacheFlagsAndSharedCache() {
        Configuration configuration = Bootstrap.newFactory().getConfiguration();
        assertThat(configuration.getMappedStatement(
                "com.jasper.mb.mapper.CacheMapper.selectUserWithRoles").isUseCache()).isTrue();
        assertThat(configuration.getMappedStatement(
                "com.jasper.mb.mapper.CacheMapper.updateRoleNameInCacheNamespace")
                .isFlushCacheRequired()).isTrue();
        assertThat(configuration.getMappedStatement(
                "com.jasper.mb.mapper.DeptMapper.selectAll").isUseCache()).isFalse();
        assertThat(configuration.getMappedStatement(
                "com.jasper.mb.mapper.DeptMapper.selectAll").getCache())
                .isSameAs(configuration.getCache("com.jasper.mb.mapper.CacheMapper"));
    }

    @Test
    void customCacheLruAndTtl() throws InterruptedException {
        LruTimedCache cache = new LruTimedCache("unit-test");
        cache.setMaxSize(2);
        cache.setTtlMs(5L);
        cache.putObject("a", "A");
        cache.putObject("b", "B");
        assertThat(cache.getObject("a")).isEqualTo("A");
        cache.putObject("c", "C"); // 超过 maxSize，最久未用的 b 被淘汰
        assertThat(cache.getObject("b")).isNull();
        assertThat(cache.getSize()).isLessThanOrEqualTo(2);

        Thread.sleep(10L);
        assertThat(cache.getObject("a")).isNull(); // TTL 过期
        assertThat(LruTimedCache.expireCount()).isPositive();
    }
}
