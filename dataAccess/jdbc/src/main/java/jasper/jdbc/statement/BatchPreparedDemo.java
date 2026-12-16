package jasper.jdbc.statement;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Arrays;

/**
 * @author jasper
 * @since 2026-12-16 <br>
 */
public class BatchPreparedDemo {

    private static final String URL = "jdbc:postgresql://localhost:5432/java_lab";
    private static final String USER = "jasper";
    private static final String PASSWORD = "passwd";

    public static void main(String[] args) throws SQLException {
        long suffix = System.currentTimeMillis();
        String[] usernames = {"batch_a_" + suffix, "batch_b_" + suffix, "batch_c_" + suffix};

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                PreparedStatement ps =
                        conn.prepareStatement("INSERT INTO sys_user(username, password, nickname) VALUES (?, ?, ?)")) {

            for (String username : usernames) {
                ps.setString(1, username);
                ps.setString(2, "$2y$10$v6KMXqIsaOQy3dBMV9Um0eTpxeKL7yGJiNiEa7iafrFXJk.Fij5SW");
                ps.setString(3, username);
                ps.addBatch();
            }
            int[] counts = ps.executeBatch();
            System.out.println("batch results = " + Arrays.toString(counts));
        }
    }
}
