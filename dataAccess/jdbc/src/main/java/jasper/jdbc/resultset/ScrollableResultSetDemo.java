package jasper.jdbc.resultset;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * @author jasper
 * @since 2026-12-16 <br>
 */
public class ScrollableResultSetDemo {

    private static final String URL = "jdbc:postgresql://localhost:5432/java_lab";
    private static final String USER = "jasper";
    private static final String PASSWORD = "passwd";

    public static void main(String[] args) throws SQLException {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                Statement st =
                        conn.createStatement(
                                ResultSet.TYPE_SCROLL_INSENSITIVE, // 可滚动，对结果做快照
                                ResultSet.CONCUR_READ_ONLY); // 只读
                ResultSet rs = st.executeQuery("SELECT id, username FROM sys_user ORDER BY id")) {

            rs.last(); // 移动到最后一行
            int count = rs.getRow(); // 当前行号（从 1 开始）
            System.out.println("total rows = " + count);

            rs.beforeFirst(); // 回到第一行之前
            while (rs.next()) {
                System.out.println(rs.getLong("id") + " | " + rs.getString("username"));
            }
        }
    }
}
