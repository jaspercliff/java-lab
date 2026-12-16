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
public class NullHandlingDemo {

    private static final String URL = "jdbc:postgresql://localhost:5432/java_lab";
    private static final String USER = "jasper";
    private static final String PASSWORD = "passwd";

    public static void main(String[] args) throws SQLException {
        // 种子数据中 admin 的 dept_id = 1，新建的 zhangsan 的 dept_id 为 NULL
        String sql = "SELECT id, username, dept_id FROM sys_user ORDER BY id";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int deptId = rs.getInt("dept_id");
                if (rs.wasNull()) {
                    // wasNull() 必须紧跟在 getInt 之后
                    System.out.println(rs.getString("username") + ": dept_id is NULL");
                } else {
                    System.out.println(rs.getString("username") + ": dept_id = " + deptId);
                }

                // 或者直接用包装类型，null 语义更清晰
                Long deptId2 = rs.getObject("dept_id", Long.class);
                if (deptId2 == null) {
                    System.out.println(rs.getString("username") + ": dept_id2 is null");
                }
            }
        }
    }
}
