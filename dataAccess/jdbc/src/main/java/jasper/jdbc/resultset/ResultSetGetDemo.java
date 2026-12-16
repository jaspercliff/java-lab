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
public class ResultSetGetDemo {

    private static final String URL = "jdbc:postgresql://localhost:5432/java_lab";
    private static final String USER = "jasper";
    private static final String PASSWORD = "passwd";

    public static void main(String[] args) throws SQLException {
        String sql = "SELECT id, username, nickname, points, dept_id FROM sys_user ORDER BY id";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                long id = rs.getLong(1); // 按列序号，从 1 开始
                String username = rs.getString("username"); // 按列标签，不区分大小写
                Integer points = rs.getObject("points", Integer.class); // 可为 null
                Long deptId = rs.getObject("dept_id", Long.class);
                System.out.println(id + " | " + username + " | points=" + points + " | deptId=" + deptId);
            }
        }
    }
}
