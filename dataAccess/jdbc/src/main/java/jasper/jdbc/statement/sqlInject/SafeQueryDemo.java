package jasper.jdbc.statement.sqlInject;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * @author jasper
 * @since 2026-12-16 <br>
 */
public class SafeQueryDemo {

    private static final String URL = "jdbc:postgresql://localhost:5432/java_lab";
    private static final String USER = "jasper";
    private static final String PASSWORD = "passwd";

    public static void main(String[] args) throws SQLException {
        String userInput = "x' OR '1'='1";
        String sql = "SELECT id, username FROM sys_user WHERE username = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, userInput);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.println("匹配到 " + rs.getString("username"));
                } else {
                    System.out.println("无匹配记录（参数被当作普通字符串值）");
                }
            }
        }
    }
}
