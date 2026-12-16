package jasper.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.SQLTimeoutException;
import java.sql.SQLTransientConnectionException;

/**
 * @author jasper
 * @since 2026-12-16 <br>
 */
public class SqlExceptionDemo {

    private static final String URL = "jdbc:postgresql://localhost:5432/java_lab";
    private static final String USER = "jasper";
    private static final String PASSWORD = "passwd";

    public static void main(String[] args) {
        String sql = "INSERT INTO sys_user(username, password, nickname) VALUES (?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                PreparedStatement ps = conn.prepareStatement(sql)) {

            // 故意插入重复用户名 admin，触发唯一约束冲突
            ps.setString(1, "admin");
            ps.setString(2, "$2y$10$v6KMXqIsaOQy3dBMV9Um0eTpxeKL7yGJiNiEa7iafrFXJk.Fij5SW");
            ps.setString(3, "重复用户");
            ps.executeUpdate();

        } catch (SQLIntegrityConstraintViolationException e) {
            // 唯一键冲突、外键约束（部分驱动映射到该子类）
            System.out.println("约束冲突: " + e.getMessage());
        } catch (SQLTimeoutException e) {
            // 查询/连接超时
            System.out.println("超时: " + e.getMessage());
        } catch (SQLTransientConnectionException e) {
            // 连接暂时不可用（连接池常见）
            System.out.println("连接不可用: " + e.getMessage());
        } catch (SQLException e) {
            System.err.printf(
                    "SQLState=%s, errorCode=%d, message=%s%n", e.getSQLState(), e.getErrorCode(), e.getMessage());
        }
    }
}
