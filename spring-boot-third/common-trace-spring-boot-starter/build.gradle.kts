plugins {
    // 与其他 common starter 统一：Java 21 toolchain + api/implementation 依赖边界
    id("java-library-convention")
    `maven-publish`
}

group = "com.jasper"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation(libs.slf4j.api) // MDC
    compileOnly(libs.jakarta.servlet)
    implementation(platform(libs.spring.framework.bom))
    implementation(libs.spring.context)
    implementation(libs.spring.boot.autoconfigure)
    implementation(libs.spring.web)
    implementation(platform(libs.spring.boot.dependencies))
    implementation(libs.spring.boot)

    annotationProcessor(platform(libs.spring.boot.dependencies))
//    让 IDE 拥有“配置提示”与“自动补全”
    annotationProcessor(libs.spring.boot.configuration.processor)

    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.jakarta.servlet)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.test {
    useJUnitPlatform()
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])
            groupId = "com.jasper"
            artifactId = "common-trace-spring-boot-starter"
            version = "1.0.0"
        }
    }
}
