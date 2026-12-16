package jasper.jdbc.transaction;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * @author jasper
 * @since 2026-12-16 <br>
 */
public class IsolationLevelDemo {

    private static final String URL = "jdbc:postgresql://localhost:5432/java_lab";
    private static final String USER = "jasper";
    private static final String PASSWORD = "passwd";

    public static void main(String[] args) throws SQLException {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            // 隔离级别必须在事务开始前设置
            conn.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            int level = conn.getTransactionIsolation();
            System.out.println("isolation = " + level); // 2 (TRANSACTION_READ_COMMITTED)

            // 判断数据库/驱动是否支持某级别
            DatabaseMetaData meta = conn.getMetaData();
            boolean supported = meta.supportsTransactionIsolationLevel(Connection.TRANSACTION_SERIALIZABLE);
            System.out.println("supports SERIALIZABLE = " + supported);
        }
    }
}
