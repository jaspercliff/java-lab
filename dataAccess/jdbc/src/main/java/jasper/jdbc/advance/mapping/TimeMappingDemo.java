package jasper.jdbc.advance.mapping;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @author jasper
 * @since 2026-12-16 <br>
 */
public class TimeMappingDemo {

    private static final String URL = "jdbc:postgresql://localhost:5432/java_lab";
    private static final String USER = "jasper";
    private static final String PASSWORD = "passwd";

    public static void main(String[] args) throws SQLException {
        String sql =
                """
                INSERT INTO sys_user(username, password, nickname, birthday, last_login_at)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, "time_" + System.currentTimeMillis());
            ps.setString(2, "$2y$10$v6KMXqIsaOQy3dBMV9Um0eTpxeKL7yGJiNiEa7iafrFXJk.Fij5SW");
            ps.setString(3, "时间映射");
            ps.setObject(4, LocalDate.of(1999, 12, 31));
            ps.setObject(5, LocalDateTime.now());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    try (PreparedStatement query =
                            conn.prepareStatement("SELECT birthday, last_login_at FROM sys_user WHERE id = ?")) {
                        query.setLong(1, id);
                        try (ResultSet rs = query.executeQuery()) {
                            if (rs.next()) {
                                LocalDate birthday = rs.getObject("birthday", LocalDate.class);
                                LocalDateTime lastLoginAt = rs.getObject("last_login_at", LocalDateTime.class);
                                System.out.println("birthday=" + birthday + ", lastLoginAt=" + lastLoginAt);
                            }
                        }
                    }
                }
            }
        }
    }
}
