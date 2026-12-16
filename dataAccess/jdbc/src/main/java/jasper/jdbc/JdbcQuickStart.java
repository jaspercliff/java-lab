package jasper.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

import jasper.jdbc.constants.JDBCConstants;

/**
 * @author jasper
 * @since 2026-12-15 <br>
 */
public class JdbcQuickStart {

    public static void main(String[] args) throws SQLException {
        String sql = "SELECT id, username, nickname, created_at FROM sys_user WHERE id = ?";

        try (Connection conn =
                        DriverManager.getConnection(JDBCConstants.URL, JDBCConstants.USER, JDBCConstants.PASSWORD);
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, 1L);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long id = rs.getLong("id");
                    String username = rs.getString("username");
                    String nickname = rs.getString("nickname");
                    LocalDateTime createdAt = rs.getObject("created_at", LocalDateTime.class);
                    System.out.println(id + " | " + username + " | " + nickname + " | " + createdAt);
                }
            }
        }
    }
}
