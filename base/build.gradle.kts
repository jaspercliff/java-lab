plugins {
    id("java-library-convention")
    //其他模块可以通过 testImplementation(testFixtures(project(":base"))) 引用它提供的测试辅助代码
    // see resilience4j-circuitbreaker build.gradle.kts
    id("java-test-fixtures")
}

dependencies{
    // 实体类上暴露了 MP 注解，用 api 保证下游模块编译时能解析注解元数据
    api("com.baomidou:mybatis-plus-annotation:3.5.17")
    api(libs.flyway)
    api(libs.flyway.pg)
    api(libs.postgresql)
}

tasks.register<JavaExec>("migrateBase") {
    group = "database"
    description = "手动执行 base 模块的 Flyway 脚本"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("com.jasper.LabDatabase")
}
