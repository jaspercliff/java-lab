package jasper.jdbc.resultset;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;

/**
 * @author jasper
 * @since 2026-12-16 <br>
 */
public class ResultSetMetaDataDemo {

    private static final String URL = "jdbc:postgresql://localhost:5432/java_lab";
    private static final String USER = "jasper";
    private static final String PASSWORD = "passwd";

    public static void main(String[] args) throws SQLException {
        String sql = "SELECT id, username AS name, status, created_at FROM sys_user ORDER BY id LIMIT 3";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            ResultSetMetaData meta = rs.getMetaData();
            int columnCount = meta.getColumnCount();
            for (int i = 1; i <= columnCount; i++) {
                String label = meta.getColumnLabel(i); // 列标签/别名
                String name = meta.getColumnName(i); // 列名
                int sqlType = meta.getColumnType(i); // java.sql.Types
                String typeName = meta.getColumnTypeName(i); // 数据库类型名，如 varchar / int8
                int nullable = meta.isNullable(i);
                System.out.printf(
                        "%d label=%s name=%s type=%d/%s nullable=%d%n", i, label, name, sqlType, typeName, nullable);
            }

            while (rs.next()) {
                System.out.println(rs.getLong("id") + " | " + rs.getString("name"));
            }
        }
    }
}
