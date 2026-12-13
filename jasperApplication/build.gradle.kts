plugins {
    id("spring-boot-convention")
}

dependencies {
    implementation(project(":spring-boot:common-web-spring-boot-starter"))
    implementation(libs.mybatis.plus)
    implementation(libs.mybatis.plus.jsqlparser)
    implementation(libs.springdoc.openapi.starter.webmvc.ui)

    implementation(project(":dataAccess:database"))

}

