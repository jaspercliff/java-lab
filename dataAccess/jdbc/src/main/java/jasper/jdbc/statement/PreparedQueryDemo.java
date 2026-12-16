package jasper.jdbc.statement;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

/**
 * @author jasper
 * @since 2026-12-16 <br/>
 */
public class PreparedQueryDemo {

    private static final String URL = "jdbc:postgresql://localhost:5432/java_lab";
    private static final String USER = "jasper";
    private static final String PASSWORD = "passwd";

    public static void main(String[] args) throws SQLException {
        String sql = """
                SELECT id, username, nickname, points, created_at
                FROM sys_user
                WHERE status = ? AND dept_id = ?
                ORDER BY created_at DESC
                LIMIT ?
                """;

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, 1);
            ps.setLong(2, 2L);
            ps.setInt(3, 20);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LocalDateTime createdAt = rs.getObject("created_at", LocalDateTime.class);
                    System.out.println(rs.getLong("id") + " | " + rs.getString("username")
                            + " | " + rs.getString("nickname") + " | " + rs.getInt("points")
                            + " | " + createdAt);
                }
            }
        }
    }
}

