package jasper.jdbc.transaction;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * @author jasper
 * @since 2026-12-16 <br/>
 */
public class TransferPointsDemo {

    private static final String URL = "jdbc:postgresql://localhost:5432/java_lab";
    private static final String USER = "jasper";
    private static final String PASSWORD = "passwd";

    public static void main(String[] args) throws SQLException {
        long fromId = 2L;
        long toId = 3L;
        int amount = 1;

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            System.out.println("autoCommit = " + conn.getAutoCommit()); // true

            conn.setAutoCommit(false);   // 开启事务
            try {
                // 同一连接上的多条 SQL 处于同一事务：两个用户之间转移积分
                try (PreparedStatement debit = conn.prepareStatement(
                        "UPDATE sys_user SET points = points - ? WHERE id = ?")) {
                    debit.setInt(1, amount);
                    debit.setLong(2, fromId);
                    debit.executeUpdate();
                }

                try (PreparedStatement credit = conn.prepareStatement(
                        "UPDATE sys_user SET points = points + ? WHERE id = ?")) {
                    credit.setInt(1, amount);
                    credit.setLong(2, toId);
                    credit.executeUpdate();
                }

                conn.commit();
                System.out.println("committed: " + amount + " points transferred");
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true); // 归还连接池前恢复默认状态
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT id, username, points FROM sys_user WHERE id IN (?, ?) ORDER BY id")) {
                ps.setLong(1, fromId);
                ps.setLong(2, toId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        System.out.println(rs.getLong("id") + " | "
                                + rs.getString("username") + " | points=" + rs.getInt("points"));
                    }
                }
            }
        }
    }
}

