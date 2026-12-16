package jasper.jdbc.advance.mapping;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;

/**
 * @author jasper
 * @since 2026-12-16 <br>
 */
public class SetNullDemo {

    private static final String URL = "jdbc:postgresql://localhost:5432/java_lab";
    private static final String USER = "jasper";
    private static final String PASSWORD = "passwd";

    public static void main(String[] args) throws SQLException {
        String sql =
                """
                INSERT INTO sys_user(username, password, nickname, email, dept_id, birthday)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, "nulls_" + System.currentTimeMillis());
            ps.setString(2, "$2y$10$v6KMXqIsaOQy3dBMV9Um0eTpxeKL7yGJiNiEa7iafrFXJk.Fij5SW");
            ps.setString(3, "空值演示");
            // 不要用 ps.setObject(i, null)：驱动无法推断 SQL 类型时，Oracle 等数据库会报错，
            // PostgreSQL 驱动在部分上下文也可能报「can't infer the type of parameter」
            ps.setNull(4, Types.VARCHAR); // email
            ps.setNull(5, Types.BIGINT); // dept_id
            ps.setNull(6, Types.DATE); // birthday
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    try (PreparedStatement query =
                            conn.prepareStatement("SELECT email, dept_id, birthday FROM sys_user WHERE id = ?")) {
                        query.setLong(1, id);
                        try (ResultSet rs = query.executeQuery()) {
                            if (rs.next()) {
                                System.out.println(
                                        "email="
                                                + rs.getString("email")
                                                + ", deptId="
                                                + rs.getObject("dept_id", Long.class)
                                                + ", birthday="
                                                + rs.getObject("birthday", java.time.LocalDate.class));
                            }
                        }
                    }
                }
            }
        }
    }
}
