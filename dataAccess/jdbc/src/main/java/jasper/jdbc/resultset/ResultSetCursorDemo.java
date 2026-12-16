package jasper.jdbc.resultset;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * @author jasper
 * @since 2026-12-16 <br>
 */
public class ResultSetCursorDemo {

    private static final String URL = "jdbc:postgresql://localhost:5432/java_lab";
    private static final String USER = "jasper";
    private static final String PASSWORD = "passwd";

    public static void main(String[] args) throws SQLException {
        String sql = "SELECT id, username, nickname FROM sys_user ORDER BY id";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            // 初始位置在第一行之前
            while (rs.next()) { // 游标下移一行，有数据返回 true
                String username = rs.getString("username");
                System.out.println(rs.getRow() + " -> " + username);
            }
            System.out.println("isAfterLast = " + rs.isAfterLast()); // 循环结束后游标在 afterLast
        }
    }
}
