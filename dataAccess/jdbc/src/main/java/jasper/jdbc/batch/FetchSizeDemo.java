package jasper.jdbc.batch;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * @author jasper
 * @since 2026-12-16 <br>
 *     PostgreSQL 驱动默认 fetchSize = 0，执行查询时会把全部结果行读入客户端内存后再交给 ResultSet。表有几十万行时，内存占用会急剧上升，甚至 OOM
 */
public class FetchSizeDemo {

    private static final String URL = "jdbc:postgresql://localhost:5432/java_lab";
    private static final String USER = "jasper";
    private static final String PASSWORD = "passwd";

    public static void main(String[] args) throws SQLException {
        String sql = "SELECT id, username, nickname FROM sys_user ORDER BY id";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            conn.setAutoCommit(false); // 流式读取必须关闭 autoCommit

            try (PreparedStatement ps =
                    conn.prepareStatement(sql, ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY)) {
                ps.setFetchSize(500); // 每批从数据库取 500 行

                try (ResultSet rs = ps.executeQuery()) {
                    int count = 0;
                    while (rs.next()) {
                        count++;
                        if (count <= 3) {
                            System.out.println(rs.getLong("id") + " | " + rs.getString("username"));
                        }
                    }
                    System.out.println("total rows = " + count);
                }
            }

            conn.commit(); // 读取完成后结束事务
        }
    }
}
