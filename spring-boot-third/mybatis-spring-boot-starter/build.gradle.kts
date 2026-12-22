plugins {
    id("spring-boot-convention")
}

dependencies {
  implementation(libs.spring.boot.starter.web)
  implementation(libs.mybatis.spring.boot.starter)
  implementation(project(":spring-boot-third:common-spring-boot-starter"))
}
