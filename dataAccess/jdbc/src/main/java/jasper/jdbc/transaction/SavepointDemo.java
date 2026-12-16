package jasper.jdbc.transaction;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Savepoint;

/**
 * @author jasper
 * @since 2026-12-16 <br>
 */
public class SavepointDemo {

    private static final String URL = "jdbc:postgresql://localhost:5432/java_lab";
    private static final String USER = "jasper";
    private static final String PASSWORD = "passwd";

    public static void main(String[] args) throws SQLException {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            conn.setAutoCommit(false);
            try {
                updateNickname(conn, 1L, "超级管理员");

                Savepoint sp = conn.setSavepoint("after_user");

                try {
                    // (user_id=1, role_id=1) 在种子数据中已存在，触发唯一约束冲突
                    assignRole(conn, 1L, 1L);
                } catch (SQLException e) {
                    System.out.println("assignRole failed: " + e.getMessage());
                    conn.rollback(sp); // 只回滚角色绑定，昵称修改保留
                    System.out.println("rolled back to savepoint " + sp.getSavepointName());
                }

                conn.commit();
                System.out.println("transaction committed");
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    static void updateNickname(Connection conn, long userId, String nickname) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE sys_user SET nickname = ? WHERE id = ?")) {
            ps.setString(1, nickname);
            ps.setLong(2, userId);
            ps.executeUpdate();
        }
    }

    static void assignRole(Connection conn, long userId, long roleId) throws SQLException {
        try (PreparedStatement ps =
                conn.prepareStatement("INSERT INTO sys_user_role(user_id, role_id) VALUES (?, ?)")) {
            ps.setLong(1, userId);
            ps.setLong(2, roleId);
            ps.executeUpdate();
        }
    }
}
