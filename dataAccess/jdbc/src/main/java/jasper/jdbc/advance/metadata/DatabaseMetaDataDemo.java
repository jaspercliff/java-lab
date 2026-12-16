package jasper.jdbc.advance.metadata;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * @author jasper
 * @since 2026-12-16 <br>
 */
public class DatabaseMetaDataDemo {

    private static final String URL = "jdbc:postgresql://localhost:5432/java_lab";
    private static final String USER = "jasper";
    private static final String PASSWORD = "passwd";

    public static void main(String[] args) throws SQLException {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            DatabaseMetaData meta = conn.getMetaData();

            System.out.println(meta.getDatabaseProductName()); // PostgreSQL
            System.out.println(meta.getDatabaseProductVersion());
            System.out.println(meta.getDatabaseMajorVersion());
            System.out.println(meta.getDatabaseMinorVersion());
            System.out.println(meta.getDriverName()); // PostgreSQL JDBC Driver
            System.out.println(meta.getDriverVersion());
            System.out.println(meta.getURL());
            System.out.println(meta.getUserName());
        }
    }
}
