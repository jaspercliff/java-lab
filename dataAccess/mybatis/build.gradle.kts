plugins {
    id("java-library-convention")
    id("java-test-convention")
}

dependencies {
    // 原生 MyBatis（不带 Spring 集成、不带 MyBatis-Plus）
    implementation(libs.mybatis)

    implementation(project(":dataAccess:database"))

    // Spring Boot BOM 只用于统一三方依赖版本（不引入 Boot 本身）
    implementation(platform(libs.spring.boot.dependencies))
    // JSON 自定义 TypeHandler 演示
    implementation(libs.jackson2.databind)
    implementation(libs.jackson.datatype.jsr310)

    implementation(libs.slf4j.api)
    runtimeOnly(libs.logback.classic)
}
