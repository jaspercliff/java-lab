plugins {
    id("java-library-convention")
}

group = "com.jasper"
version = "1.0.0"

dependencies {
    // 版本由 Spring Boot BOM 统一管理，与 trace starter 保持同一套依赖声明方式
    // api 出去的依赖没有版本号，BOM 必须以 api 暴露，否则下游（如 common-spring-boot-starter）解析不到版本
    api(platform(libs.spring.boot.dependencies))

    // 全局异常处理依赖 spring-webmvc + jackson；参数校验异常依赖 hibernate-validator
    // 对外暴露的 GlobalExceptionHandler / ApiResultResponseAdvice / AccessLogFilter 等类型
    // 在签名或父类中使用了 Spring MVC / Servlet 类型，DateRange / DateRangeValidator 使用了
    // jakarta.validation 类型，因此必须是 api，不能是 implementation
    api(libs.spring.boot.starter.web)
    api(libs.spring.boot.starter.validation)
    implementation(libs.jackson.datatype.jsr310)

    // ApiResult / ResultCode / BusinessException 来自 common-core，需对使用者可见
    api("com.jasper:common-core:1.0.0")

    // 脱敏匹配器与 @Sensitive 由 security starter 提供，web 的异常处理/访问日志直接复用
    api(project(":spring-boot-third:common-security-spring-boot-starter"))

    // Feign 异常归一化：可选依赖，使用方引入 openFeign 时才装配对应 advice
    compileOnly(libs.feign.core)

    // 让 IDE 拥有配置项提示与自动补全
    annotationProcessor(platform(libs.spring.boot.dependencies))
    annotationProcessor(libs.spring.boot.configuration.processor)

    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.feign.core)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}
