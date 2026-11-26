plugins {
    id("java-library-convention")
}

dependencies {
    implementation(project(":dataAccess:database"))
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
