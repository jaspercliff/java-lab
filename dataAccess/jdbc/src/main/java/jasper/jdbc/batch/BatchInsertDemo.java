package jasper.jdbc.batch;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * @author jasper
 * @since 2026-12-16 <br>
 */
public class BatchInsertDemo {

    private static final String URL = "jdbc:postgresql://localhost:5432/java_lab";
    private static final String USER = "jasper";
    private static final String PASSWORD = "passwd";
    private static final String PASSWORD_HASH = "$2y$10$v6KMXqIsaOQy3dBMV9Um0eTpxeKL7yGJiNiEa7iafrFXJk.Fij5SW";

    record NewUser(String username, String password, String nickname) {}

    public static void main(String[] args) throws SQLException {
        long suffix = System.currentTimeMillis();
        List<NewUser> users = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            users.add(new NewUser("batch" + i + "_" + suffix, PASSWORD_HASH, "批量用户" + i));
        }

        String sql = "INSERT INTO sys_user(username, password, nickname) VALUES (?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                PreparedStatement ps = conn.prepareStatement(sql)) {

            conn.setAutoCommit(false);
            int batchSize = 500;
            int count = 0;
            int total = 0;

            try {
                for (NewUser user : users) {
                    ps.setString(1, user.username());
                    ps.setString(2, user.password());
                    ps.setString(3, user.nickname());
                    ps.addBatch();

                    if (++count % batchSize == 0) {
                        // 1成功影响 1 行
                        // 0成功执行，但没有影响任何行
                        // Statement.SUCCESS_NO_INFO（-2）执行成功，但无法确定影响行数
                        // Statement.EXECUTE_FAILED（-3）执行失败
                        for (int rows : ps.executeBatch()) {
                            total += Math.max(rows, 0);
                        }
                        conn.commit();
                        ps.clearBatch();
                    }
                }
                if (count % batchSize != 0) {
                    for (int rows : ps.executeBatch()) {
                        total += Math.max(rows, 0);
                    }
                    conn.commit();
                }
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

            System.out.println("inserted rows = " + total);
        }
    }
}
