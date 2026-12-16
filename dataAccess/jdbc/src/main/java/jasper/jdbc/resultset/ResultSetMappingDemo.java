package jasper.jdbc.resultset;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * @author jasper
 * @since 2026-12-16 <br>
 */
public class ResultSetMappingDemo {

    private static final String URL = "jdbc:postgresql://localhost:5432/java_lab";
    private static final String USER = "jasper";
    private static final String PASSWORD = "passwd";

    public record SysUser(long id, String username, String nickname, int status) {}

    public static void main(String[] args) throws SQLException {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            List<SysUser> users = findByStatus(conn, 1);
            users.forEach(System.out::println);
        }
    }

    public static List<SysUser> findByStatus(Connection conn, int status) throws SQLException {
        String sql = "SELECT id, username, nickname, status FROM sys_user WHERE status = ? ORDER BY id";
        List<SysUser> result = new ArrayList<>();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(
                            new SysUser(
                                    rs.getLong("id"),
                                    rs.getString("username"),
                                    rs.getString("nickname"),
                                    rs.getInt("status")));
                }
            }
        }
        return result;
    }
}
