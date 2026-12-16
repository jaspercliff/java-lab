package jasper.jdbc.statement.sqlInject;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * @author jasper
 * @since 2026-12-16 <br/>
 */
public class StatementInjectionDemo {

    private static final String URL = "jdbc:postgresql://localhost:5432/java_lab";
    private static final String USER = "jasper";
    private static final String PASSWORD = "passwd";

    public static void main(String[] args) throws SQLException {
        // 危险！userInput 模拟恶意输入
        String userInput = "x' OR '1'='1";
        String sql = "SELECT id, username FROM sys_user WHERE username = '" + userInput + "'";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                System.out.println(rs.getLong("id") + " | " + rs.getString("username"));
            }
        }
    }
}

