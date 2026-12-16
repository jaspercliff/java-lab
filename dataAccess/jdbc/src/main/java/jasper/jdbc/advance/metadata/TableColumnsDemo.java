package jasper.jdbc.advance.metadata;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * @author jasper
 * @since 2026-12-16 <br>
 */
public class TableColumnsDemo {

    private static final String URL = "jdbc:postgresql://localhost:5432/java_lab";
    private static final String USER = "jasper";
    private static final String PASSWORD = "passwd";

    public static void main(String[] args) throws SQLException {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            DatabaseMetaData meta = conn.getMetaData();

            // 查询当前 schema 下所有表
            System.out.println("== tables ==");
            try (ResultSet tables = meta.getTables(null, "public", "%", new String[] {"TABLE"})) {
                while (tables.next()) {
                    String tableName = tables.getString("TABLE_NAME");
                    String remarks = tables.getString("REMARKS");
                    System.out.println(tableName + " - " + remarks);
                }
            }

            // 查询某张表的列
            System.out.println("== sys_user columns ==");
            try (ResultSet columns = meta.getColumns(null, "public", "sys_user", "%")) {
                while (columns.next()) {
                    String columnName = columns.getString("COLUMN_NAME");
                    String typeName = columns.getString("TYPE_NAME");
                    int size = columns.getInt("COLUMN_SIZE");
                    boolean nullable = columns.getInt("NULLABLE") == DatabaseMetaData.columnNullable;
                    System.out.printf("%s %s(%d) nullable=%s%n", columnName, typeName, size, nullable);
                }
            }
        }
    }
}
