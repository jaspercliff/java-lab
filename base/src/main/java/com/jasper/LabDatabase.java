package com.jasper;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

import org.flywaydb.core.Flyway;

public final class LabDatabase {

    public static final String JDBC_MIGRATION_LOCATION = "classpath:db/migration";

    public static final String BASE_MIGRATION_LOCATION = "classpath:db/base/migration";

    public static final String BASE_SCHEMA = "public";

    public static final String BASE_HISTORY_TABLE = "flyway_schema_history_base";

    private static final Properties DEFAULTS = loadDefaults();

    private LabDatabase() {}

    public static Connection connect() throws SQLException {
        // 旧版本需要 class.forname 加载 现在通过spi机制 serviceLoader加载
        return DriverManager.getConnection(url(), user(), password());
    }

    public static Connection connect(String schema) throws SQLException {
        return DriverManager.getConnection(url(schema), user(), password());
    }

    public static String url() {
        return System.getProperty(
                "jdbc.url", System.getProperty("jasper.db.url", DEFAULTS.getProperty("jasper.db.url")));
    }

    public static String url(String schema) {
        String url = url();
        if (schema == null || schema.isBlank()) {
            return url;
        }
        return url + (url.contains("?") ? "&" : "?") + "currentSchema=" + schema;
    }

    public static String user() {
        return System.getProperty(
                "jdbc.user", System.getProperty("jasper.db.username", DEFAULTS.getProperty("jasper.db.username")));
    }

    public static String password() {
        return System.getProperty(
                "jdbc.password", System.getProperty("jasper.db.password", DEFAULTS.getProperty("jasper.db.password")));
    }

    public static void migrateJdbc() {
        migrate("public", "flyway_schema_history_jdbc", JDBC_MIGRATION_LOCATION);
    }

    /** 执行 base 模块的 RBAC 等公共 SQL（schema: public，history: flyway_schema_history_base）。 */
    public static void migrateBase() {
        migrate(BASE_SCHEMA, BASE_HISTORY_TABLE, BASE_MIGRATION_LOCATION);
    }

    public static void main(String[] args) {
        migrateBase();
    }

    public static void migrate(String schema, String historyTable) {
        migrate(schema, historyTable, "classpath:db/migration");
    }

    public static void migrate(String schema, String historyTable, String locations) {
        migrate(url(schema), user(), password(), schema, historyTable, locations);
    }

    public static void migrate(
            String url, String user, String password, String schema, String historyTable, String locations) {
        Flyway.configure()
                .dataSource(url, user, password)
                .locations(locations)
                .schemas(schema)
                .defaultSchema(schema)
                .createSchemas(true)
                .table(historyTable)
                .baselineOnMigrate(true)
                .baselineVersion("0")
                .cleanDisabled(true)
                .load()
                .migrate();
    }

    private static Properties loadDefaults() {
        Properties properties = new Properties();
        try (InputStream input = LabDatabase.class.getResourceAsStream("/lab-base-database.properties")) {
            properties.load(input);
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
        return properties;
    }
}
