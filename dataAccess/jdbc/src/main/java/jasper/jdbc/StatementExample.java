package jasper.jdbc;

import jasper.database.LabDatabase;

import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

@Slf4j
public class StatementExample {
    public static void main(String[] args) {
        LabDatabase.migrateJdbc();

        try (Connection connection = LabDatabase.connect();
                Statement statement = connection.createStatement();
                ResultSet resultSet =
                        statement.executeQuery("SELECT id, nickname FROM public.sys_user")) {
            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                String nickname = resultSet.getString("nickname");
                System.out.println("ID: " + id + ", nickname: " + nickname);
            }
        } catch (SQLException e) {
            log.error("Statement 演示失败", e);
        }
    }
}
