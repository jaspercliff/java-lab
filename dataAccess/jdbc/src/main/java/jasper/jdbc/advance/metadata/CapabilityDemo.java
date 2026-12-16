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
public class CapabilityDemo {

    private static final String URL = "jdbc:postgresql://localhost:5432/java_lab";
    private static final String USER = "jasper";
    private static final String PASSWORD = "passwd";

    public static void main(String[] args) throws SQLException {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            DatabaseMetaData meta = conn.getMetaData();

            boolean supportsBatch = meta.supportsBatchUpdates();
            boolean supportsTx = meta.supportsTransactions();
            boolean supportsSavepoint = meta.supportsSavepoints();
            boolean supportsScroll = meta.supportsResultSetType(ResultSet.TYPE_SCROLL_INSENSITIVE);
            boolean supportsIsolation = meta.supportsTransactionIsolationLevel(Connection.TRANSACTION_SERIALIZABLE);
            String quote = meta.getIdentifierQuoteString(); // PostgreSQL 为 "\""
            int maxCols = meta.getMaxColumnsInTable();

            System.out.println(
                    "batch="
                            + supportsBatch
                            + ", tx="
                            + supportsTx
                            + ", savepoint="
                            + supportsSavepoint
                            + ", scroll="
                            + supportsScroll
                            + ", serializable="
                            + supportsIsolation
                            + ", quote="
                            + quote
                            + ", maxColumns="
                            + maxCols);
        }
    }
}
