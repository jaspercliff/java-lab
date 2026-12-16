package jasper.jdbc.advance.mapping;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

/**
 * @author jasper
 * @since 2026-12-16 <br>
 */
public class TypeMappingInsertDemo {

    private static final String URL = "jdbc:postgresql://localhost:5432/java_lab";
    private static final String USER = "jasper";
    private static final String PASSWORD = "passwd";

    public static void main(String[] args) throws SQLException {
        String sql =
                """
                INSERT INTO sys_user(username, password, nickname, gender, birthday, mfa_enabled)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, "types_" + System.currentTimeMillis());
            ps.setString(2, "$2y$10$v6KMXqIsaOQy3dBMV9Um0eTpxeKL7yGJiNiEa7iafrFXJk.Fij5SW");
            ps.setString(3, "类型映射");
            ps.setObject(4, 1); // SMALLINT
            ps.setObject(5, LocalDate.of(2000, 1, 1)); // DATE
            ps.setObject(6, true); // BOOLEAN
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    try (PreparedStatement query =
                            conn.prepareStatement("SELECT gender, birthday, mfa_enabled FROM sys_user WHERE id = ?")) {
                        query.setLong(1, id);
                        try (ResultSet rs = query.executeQuery()) {
                            if (rs.next()) {
                                System.out.println(
                                        "gender="
                                                + rs.getInt("gender")
                                                + ", birthday="
                                                + rs.getObject("birthday", LocalDate.class)
                                                + ", mfa="
                                                + rs.getBoolean("mfa_enabled"));
                            }
                        }
                    }
                }
            }
        }
    }
}
