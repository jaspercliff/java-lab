package jasper.jdbc.statement;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * @author jasper
 * @since 2026-12-16 <br>
 */
public class PreparedExecuteDemo {

    private static final String URL = "jdbc:postgresql://localhost:5432/java_lab";
    private static final String USER = "jasper";
    private static final String PASSWORD = "passwd";

    public static void main(String[] args) throws SQLException {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {

            try (PreparedStatement ps = conn.prepareStatement("UPDATE sys_user SET nickname = ? WHERE id = ?")) {
                ps.setString(1, "超级管理员");
                ps.setLong(2, 1L);
                int affected = ps.executeUpdate(); // INSERT/UPDATE/DELETE
                System.out.println("affected = " + affected);
            }

            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM sys_user WHERE status = ?")) {
                ps.setInt(1, 1);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("active users = " + rs.getInt(1));
                    }
                }
            }

            try (PreparedStatement ps = conn.prepareStatement("SELECT 1")) {
                boolean hasResult = ps.execute();
                System.out.println("hasResult = " + hasResult);
            }
        }
    }
}
