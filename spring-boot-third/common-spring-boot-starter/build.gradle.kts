plugins {
    id("java-library-convention")
}

group = "com.jasper"
version = "1.0.0"

dependencies {
    // 聚合 common 基础能力：一次引入即可获得 trace、security、web 三个 starter
    api(project(":spring-boot-third:common-trace-spring-boot-starter"))
    api(project(":spring-boot-third:common-security-spring-boot-starter"))
    api(project(":spring-boot-third:common-web-spring-boot-starter"))
}
