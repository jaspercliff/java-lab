package jasper.jdbc.advance.metadata;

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
public class ResultSetMetaDataTableDemo {

    private static final String URL = "jdbc:postgresql://localhost:5432/java_lab";
    private static final String USER = "jasper";
    private static final String PASSWORD = "passwd";

    public static void main(String[] args) throws SQLException {
        String sql = "SELECT id, username, nickname, status FROM sys_user ORDER BY id LIMIT 3";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            ResultSetMetaData meta = rs.getMetaData();
            int columnCount = meta.getColumnCount();

            // 打印表头
            for (int i = 1; i <= columnCount; i++) {
                System.out.print(meta.getColumnLabel(i) + "\t");
            }
            System.out.println();

            // 通用读取：全部按 Object 取值
            while (rs.next()) {
                for (int i = 1; i <= columnCount; i++) {
                    Object value = rs.getObject(i);
                    System.out.print((value == null ? "NULL" : value) + "\t");
                }
                System.out.println();
            }
        }
    }
}
