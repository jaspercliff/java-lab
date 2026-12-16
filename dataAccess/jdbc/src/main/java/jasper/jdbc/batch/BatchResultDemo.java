package jasper.jdbc.batch;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;

/**
 * @author jasper
 * @since 2026-12-16 <br>
 */
public class BatchResultDemo {

    private static final String URL = "jdbc:postgresql://localhost:5432/java_lab";
    private static final String USER = "jasper";
    private static final String PASSWORD = "passwd";

    public static void main(String[] args) throws SQLException {
        String sql = "INSERT INTO sys_user(username, password, nickname) VALUES (?, ?, ?)";
        long suffix = System.currentTimeMillis();

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                PreparedStatement ps = conn.prepareStatement(sql)) {

            for (int i = 0; i < 2; i++) {
                ps.setString(1, "result" + i + "_" + suffix);
                ps.setString(2, "$2y$10$v6KMXqIsaOQy3dBMV9Um0eTpxeKL7yGJiNiEa7iafrFXJk.Fij5SW");
                ps.setString(3, "结果检查" + i);
                ps.addBatch();
            }

            int[] results = ps.executeBatch();
            System.out.println("results = " + Arrays.toString(results));

            for (int i = 0; i < results.length; i++) {
                if (results[i] == Statement.EXECUTE_FAILED) {
                    System.out.println("batch item " + i + " failed");
                }
            }
        }
    }
}
