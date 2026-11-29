plugins {
    id("java")
    id("io.freefair.lombok") version "9.5.0"
    `maven-publish`
}

group = "com.jasper"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.bundles.junit)
    runtimeOnly(libs.logback.classic)
    implementation(libs.slf4j.api)

    implementation(libs.mapstruct)
    annotationProcessor(libs.mapstruct.processor)
    annotationProcessor(libs.mapstruct.lombok.binding)

    // JacksonUtils 使用 Jackson 2 API（com.fasterxml.jackson.*），锁定 2.x 以保持编译与运行时一致
    implementation(libs.jackson2.databind)
    testImplementation(libs.assertj)
}

tasks.test {
    useJUnitPlatform()
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])

            groupId = "com.jasper"
            artifactId = "common-core"
            version = "1.0.0"
        }
    }
}
