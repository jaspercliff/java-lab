package jasper.jdbc;

import com.jasper.monitor.TimeTracker;

import lombok.extern.slf4j.Slf4j;

import org.flywaydb.core.Flyway;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * JDBC Batch 示例：用原生 {@code java.sql} API 对比三种批量写入方式（PostgreSQL）。
 *
 * <p>PostgreSQL JDBC 驱动默认把 Batch 里的多条 INSERT 逐条发给服务端；连接串加上 {@code reWriteBatchedInserts=true}
 * 后驱动会把它重写成多 VALUES INSERT， 网络往返从 N 次降到 N / BATCH_SIZE 次。方式三是手工拼多 VALUES 的对照写法。
 *
 * <p>表 {@code public.sys_user} 由本模块自己的 Flyway 管理（迁移脚本在 {@code resources/db/migration}，历史表 {@code
 * flyway_schema_history_jdbc}）。 同库 {@code lab_user} schema 下已有同名表，本模块所有 SQL 都显式 {@code public.} 前缀。
 *
 * <p>运行：{@code ./gradlew :dataAccess:jdbc:runJdbcBatch}（可用 {@code -Djdbc.url=... -Djdbc.user=...
 * -Djdbc.password=...} 覆盖连接信息）。
 */
@Slf4j
public final class JdbcBatchExample {

    private static final int TOTAL_ROWS = 20_000;
    private static final int BATCH_SIZE = 500;
    private static final int COLUMN_COUNT = 5;

    private JdbcBatchExample() {}

    /** 三种写入方式的统一外形：只负责写入，清理 / 校验 / 计时由 runTracked 统一处理。 */
    @FunctionalInterface
    private interface SqlWrite {
        void insert(Connection connection) throws SQLException;
    }

    public static void main(String[] args) {
        String url =
                System.getProperty(
                        "jdbc.url",
                        "jdbc:postgresql://127.0.0.1:5432/java_lab?reWriteBatchedInserts=true");
        String user = System.getProperty("jdbc.user", "jasper");
        String password = System.getProperty("jdbc.password", "passwd");

        migrate(url, user, password);

        long oneByOneMillis;
        long jdbcBatchMillis;
        long multiValuesMillis;

        try (Connection connection = DriverManager.getConnection(url, user, password)) {
            connection.setAutoCommit(false);
            try {
                oneByOneMillis =
                        runTracked(
                                connection,
                                "01 逐条 executeUpdate",
                                c -> insertOneByOne(c, TOTAL_ROWS));
                jdbcBatchMillis =
                        runTracked(
                                connection,
                                "02 addBatch / executeBatch",
                                c -> insertWithJdbcBatch(c, TOTAL_ROWS));
                multiValuesMillis =
                        runTracked(
                                connection,
                                "03 一条多 VALUES INSERT",
                                c -> insertWithMultiValues(c, TOTAL_ROWS));
                // 最后一次清理一并提交，保证演示结束不残留数据
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            log.error("JDBC batch 演示失败：{}", e.getMessage(), e);
            return;
        }

        log.info(
                "三种方式写入 {} 行耗时对比：逐条 {} ms / JDBC Batch {} ms / 多 VALUES {} ms",
                TOTAL_ROWS,
                oneByOneMillis,
                jdbcBatchMillis,
                multiValuesMillis);
    }

    /** 用模块自己的 Flyway 历史表管理 public.sys_user；V1 幂等，非空库先打基线再迁移。 */
    private static void migrate(String url, String user, String password) {
        Flyway.configure()
                .dataSource(url, user, password)
                .locations("classpath:db/migration")
                .schemas("public")
                .table("flyway_schema_history_jdbc")
                .baselineOnMigrate(true)
                .baselineVersion("0")
                .load()
                .migrate();
    }

    private static long runTracked(Connection connection, String name, SqlWrite write)
            throws SQLException {
        long millis;
        TimeTracker tracker = TimeTracker.start(name);
        try {
            clean(connection);
            write.insert(connection);
            verify(connection, TOTAL_ROWS);
            clean(connection);
            millis = tracker.elapsedMillis();
        } catch (SQLException e) {
            tracker.fail();
            throw e;
        } finally {
            tracker.close();
        }
        return millis;
    }

    /** 方式一：每条 INSERT 单独执行，网络往返次数等于行数。 */
    private static void insertOneByOne(Connection connection, int rows) throws SQLException {
        String sql =
                "INSERT INTO public.sys_user (username, password, nickname, email, status) VALUES"
                        + " (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < rows; i++) {
                bindRow(statement, 1, i);
                statement.executeUpdate();
            }
        }
    }

    /** 方式二：JDBC Batch，攒够一批再发给服务端（驱动配合 reWriteBatchedInserts 重写成多 VALUES）。 */
    private static void insertWithJdbcBatch(Connection connection, int rows) throws SQLException {
        String sql =
                "INSERT INTO public.sys_user (username, password, nickname, email, status) VALUES"
                        + " (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < rows; i++) {
                bindRow(statement, 1, i);
                statement.addBatch();
                if ((i + 1) % BATCH_SIZE == 0) {
                    executeBatch(statement);
                }
            }
            // 余数兜底：行数不是 BATCH_SIZE 整数倍时补发最后一批（rows 是运行期参数，不做常量折叠）
            if (rows % BATCH_SIZE != 0) {
                executeBatch(statement);
            }
        }
    }

    private static void executeBatch(PreparedStatement statement) throws SQLException {
        int[] results = statement.executeBatch();
        for (int result : results) {
            if (result == Statement.EXECUTE_FAILED) {
                throw new SQLException("executeBatch 返回 EXECUTE_FAILED，批量执行失败");
            }
            // SUCCESS_NO_INFO(-2) 表示驱动未返回准确行数，不能据此判定失败
        }
        statement.clearBatch();
    }

    /** 方式三：手工拼一条多 VALUES INSERT，参数仍全部用占位符，不接受外部 SQL 片段。 */
    private static void insertWithMultiValues(Connection connection, int rows) throws SQLException {
        String prefix =
                "INSERT INTO public.sys_user (username, password, nickname, email, status) VALUES ";
        for (int offset = 0; offset < rows; offset += BATCH_SIZE) {
            int size = Math.min(BATCH_SIZE, rows - offset);
            StringBuilder sql = new StringBuilder(prefix);
            for (int i = 0; i < size; i++) {
                if (i > 0) {
                    sql.append(", ");
                }
                sql.append("(?, ?, ?, ?, ?)");
            }
            try (PreparedStatement statement = connection.prepareStatement(sql.toString())) {
                for (int i = 0; i < size; i++) {
                    bindRow(statement, 1 + i * COLUMN_COUNT, offset + i);
                }
                statement.executeUpdate();
            }
        }
    }

    private static void bindRow(PreparedStatement statement, int baseIndex, int row)
            throws SQLException {
        String username = "demo-jdbc-batch-" + row;
        // 第一个？ 第二个？
        statement.setString(baseIndex, username);
        statement.setString(baseIndex + 1, "demo-pass-1234");
        statement.setString(baseIndex + 2, "批量演示用户");
        statement.setString(baseIndex + 3, username + "@lab.dev");
        statement.setInt(baseIndex + 4, 1);
    }

    private static void clean(Connection connection) throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement("DELETE FROM public.sys_user WHERE username LIKE ?")) {
            statement.setString(1, "demo-jdbc-batch-%");
            statement.executeUpdate();
        }
    }

    private static void verify(Connection connection, int expected) throws SQLException {
        int actual = count(connection);
        if (actual != expected) {
            throw new SQLException("写入行数校验失败：期望 " + expected + "，实际 " + actual);
        }
    }

    private static int count(Connection connection) throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement(
                        "SELECT COUNT(*) FROM public.sys_user WHERE username LIKE ?")) {
            statement.setString(1, "demo-jdbc-batch-%");
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1);
            }
        }
    }
}
