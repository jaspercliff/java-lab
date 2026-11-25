plugins {
    id("java-library-convention")
}

dependencies {
    // Flyway：由示例代码直接调用 migrate() 管理 public.sys_user（非 Spring Boot，程序化接入）
    implementation(libs.flyway)
    implementation(libs.flyway.pg)
    // 代码只依赖 java.sql + Flyway API，PG 驱动仅在运行时由 JDBC 4+ SPI 自动注册
    runtimeOnly(libs.postgresql)
}

tasks.register<JavaExec>("runJdbcBatch") {
    group = "application"
    description = "运行 JDBC Batch 三种写入方式的性能对比示例（PostgreSQL + Flyway）"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("jasper.jdbc.JdbcBatchExample")
    // 把 -Djdbc.xxx 透传给示例，便于覆盖默认连接信息
    listOf("jdbc.url", "jdbc.user", "jdbc.password").forEach { key ->
        System.getProperty(key)?.let { value -> systemProperty(key, value) }
    }
}
