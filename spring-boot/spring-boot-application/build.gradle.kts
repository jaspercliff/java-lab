plugins {
    id("spring-boot-convention")
}

dependencies {
    implementation(libs.spring.boot.starter.web)
    implementation(project(":spring-boot:jasper-starter:jasper-spring-boot-starter"))
    implementation(project(":spring-boot-third:common-web-spring-boot-starter"))
    implementation(project(":spring-boot-third:common-trace-spring-boot-starter"))
}
