package jasper.jdbc.advance.mapping;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * @author jasper
 * @since 2026-12-16 <br>
 */
public class TypeReadDemo {

    private static final String URL = "jdbc:postgresql://localhost:5432/java_lab";
    private static final String USER = "jasper";
    private static final String PASSWORD = "passwd";

    public static void main(String[] args) throws SQLException {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                PreparedStatement ps =
                        conn.prepareStatement(
                                "SELECT username, dept_id, points, birthday FROM sys_user WHERE id = ?")) {

            ps.setLong(1, 2L);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // 常见可用
                    Long deptId = rs.getObject("dept_id", Long.class);
                    Integer points = rs.getObject("points", Integer.class);
                    LocalDate birthday = rs.getObject("birthday", LocalDate.class);
                    System.out.println("deptId=" + deptId + ", points=" + points + ", birthday=" + birthday);

                    // 失败示例：数据库是 VARCHAR，想直接拿 Integer
                    try {
                        Integer bad = rs.getObject("username", Integer.class);
                        System.out.println("bad = " + bad);
                    } catch (SQLException e) {
                        System.out.println("username -> Integer 失败: " + e.getMessage());
                    }
                }
            }
        }
    }
}
