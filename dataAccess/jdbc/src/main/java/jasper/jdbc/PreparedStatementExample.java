package jasper.jdbc;

import jasper.database.LabDatabase;

import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@Slf4j
public class PreparedStatementExample {

    public static void main(String[] args) {
        LabDatabase.migrateJdbc();

        String query = "SELECT id, nickname FROM public.sys_user WHERE status = ? AND is_deleted = ?";
        int status = 1;
        int deleted = 0;

        try (Connection connection = LabDatabase.connect();
                PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, status);
            statement.setInt(2, deleted);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    System.out.println("User ID: " + resultSet.getInt("id"));
                    System.out.println("Name: " + resultSet.getString("nickname"));
                }
            }
        } catch (SQLException e) {
            log.error("PreparedStatement 演示失败", e);
        }
    }
}
