package com.jasper.mb;

import com.jasper.mb.entity.Gender;
import com.jasper.mb.entity.User;
import com.jasper.mb.entity.UserStatus;
import com.jasper.mb.mapper.UserMapper;
import com.jasper.mb.mapper.annotation.AnnotationCrudMapper;
import com.jasper.mb.mapper.scanned.ScannedMapper;
import com.jasper.mb.plugin.StatementStagePlugin;
import com.jasper.mb.support.CollectingResultHandler;
import org.apache.ibatis.cursor.Cursor;
import org.apache.ibatis.executor.BatchResult;
import org.apache.ibatis.session.ExecutorType;
import org.apache.ibatis.session.RowBounds;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Iterator;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 知识点：ExecutorType(SIMPLE/REUSE/BATCH)、flushStatements / @Flush、
 * Cursor 流式查询、自定义 ResultHandler、RowBounds 逻辑分页、事务提交/回滚/自动提交、
 * 延迟加载、多个 environment（UNPOOLED / MANAGED）。
 */
class ExecutorTest {

    @BeforeEach
    void reset() {
        Bootstrap.resetDb();
        StatementStagePlugin.reset();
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

    @Test
    void simpleReuseAndBatchExecutors() {
        for (ExecutorType type : ExecutorType.values()) {
            Bootstrap.resetDb();
            SqlSessionFactory factory = Bootstrap.newFactory();
            try (SqlSession session = factory.openSession(type)) {
                UserMapper mapper = session.getMapper(UserMapper.class);
                for (int i = 0; i < 3; i++) {
                    // BATCH 模式下 insert 返回的是占位值，不要断言 == 1
                    mapper.insert(newUser("exec-" + type + "-" + i));
                }
                if (type == ExecutorType.BATCH) {
                    List<BatchResult> batches = session.flushStatements();
                    assertThat(batches).isNotEmpty();
                }
                session.commit();
            }
            try (SqlSession verify = factory.openSession()) {
                assertThat(verify.getMapper(UserMapper.class).countAll()).isEqualTo(9);
            }
        }
    }

    @Test
    void annotationFlushInBatchMode() {
        try (SqlSession session = Bootstrap.newFactory().openSession(ExecutorType.BATCH)) {
            AnnotationCrudMapper mapper = session.getMapper(AnnotationCrudMapper.class);
            mapper.insertWithOptions(newUser("batch-1"));
            mapper.insertWithOptions(newUser("batch-2"));
            // @Flush 等价于 sqlSession.flushStatements()
            List<BatchResult> batches = mapper.flush();
            assertThat(batches).isNotEmpty();
            session.commit();
        }
        try (SqlSession verify = Bootstrap.newFactory().openSession()) {
            assertThat(verify.getMapper(UserMapper.class).countAll()).isEqualTo(8);
        }
    }

    @Test
    void cursorStreamingMustStayInsideSession() throws Exception {
        SqlSessionFactory factory = Bootstrap.newFactory();
        int count = 0;
        try (SqlSession session = factory.openSession();
             Cursor<User> cursor = session.getMapper(UserMapper.class).streamAll()) {
            for (Iterator<User> it = cursor.iterator(); it.hasNext(); ) {
                it.next();
                count++;
            }
        }
        assertThat(count).isEqualTo(6);
    }

    @Test
    void resultHandlerAndRowBounds() {
        try (SqlSession session = Bootstrap.newFactory().openSession()) {
            UserMapper mapper = session.getMapper(UserMapper.class);

            CollectingResultHandler<User> handler = new CollectingResultHandler<>();
            mapper.selectWithResultHandler(handler);
            assertThat(handler.size()).isEqualTo(6);
            assertThat(handler.rows().get(0).getUserName()).isEqualTo("alice");

            // RowBounds 逻辑分页：SQL 没有 LIMIT，MyBatis 取回全部后在内存截取
            List<User> page = mapper.selectWithRowBounds(new RowBounds(1, 2));
            assertThat(page).hasSize(2);
            assertThat(page.get(0).getId()).isEqualTo(2L);
            assertThat(page.get(1).getId()).isEqualTo(3L);
        }
    }

    @Test
    void commitRollbackAndAutoCommit() {
        SqlSessionFactory factory = Bootstrap.newFactory();

        // 不 commit：close 时回滚
        try (SqlSession session = factory.openSession()) {
            session.getMapper(UserMapper.class).insert(newUser("rollback-me"));
            session.rollback();
        }
        assertCount(factory, 6);

        // 显式 commit
        try (SqlSession session = factory.openSession()) {
            session.getMapper(UserMapper.class).insert(newUser("commit-me"));
            session.commit();
        }
        assertCount(factory, 7);

        // openSession(true)：每条语句自动提交
        try (SqlSession session = factory.openSession(true)) {
            session.getMapper(UserMapper.class).insert(newUser("autocommit-me"));
        }
        assertCount(factory, 8);
    }

    private static void assertCount(SqlSessionFactory factory, int expected) {
        try (SqlSession verify = factory.openSession()) {
            assertThat(verify.getMapper(UserMapper.class).countAll()).isEqualTo(expected);
        }
    }

    @Test
    void lazyLoadingOfNestedSelect() {
        SqlSessionFactory factory = Bootstrap.newFactory();
        factory.getConfiguration().setLazyLoadingEnabled(true);
        try (SqlSession session = factory.openSession()) {
            var dto = session.getMapper(UserMapper.class).selectUserWithDept(1L).get(0);
            assertThat(dto.getDept().getDeptName()).isEqualTo("研发中心");

            int before = StatementStagePlugin.prepareCount();
            // fetchType="lazy"：真正访问 roles 时才发第二条 SQL（N+1 的第二段）
            assertThat(dto.getRoles()).hasSize(2);
            assertThat(StatementStagePlugin.prepareCount()).isGreaterThan(before);
        }
    }

    @Test
    void multipleEnvironments() {
        for (String environment : List.of("pg-unpooled", "pg-managed")) {
            SqlSessionFactory factory = Bootstrap.newFactory(environment);
            assertThat(factory.getConfiguration().getEnvironment().getId()).isEqualTo(environment);
            try (SqlSession session = factory.openSession()) {
                assertThat(session.getMapper(ScannedMapper.class).countUsers()).isEqualTo(6);
            }
        }
    }
}
