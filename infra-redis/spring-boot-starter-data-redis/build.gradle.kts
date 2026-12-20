plugins {
    id("spring-boot-convention")
}

dependencies {
    implementation(libs.spring.boot.starter.data.redis)
    implementation(libs.spring.boot.starter.test)
    implementation(project(":spring-boot-third:common-web-spring-boot-starter"))
}

// 父项目只给自身的 test 任务配置了 JUnit Platform，子模块需要单独开启，否则 JUnit 5 测试不会被发现
tasks.test {
    useJUnitPlatform()
}
