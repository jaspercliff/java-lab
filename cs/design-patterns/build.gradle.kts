plugins {
    id("java-library-convention")
    id("java-test-convention")
}

dependencies {
    // proxy 动态代理示例使用 CGLIB 生成子类代理
    implementation(libs.cglib)
}

// CGLIB 3.3.0 在 Java 21 下需要开放 java.lang，避免生成代理类时被模块系统拦截。
tasks.withType<JavaExec>().configureEach {
    jvmArgs("--add-opens=java.base/java.lang=ALL-UNNAMED")
}

tasks.register<JavaExec>("runCglibProxyDemo") {
    group = "application"
    description = "Run the CGLIB dynamic proxy demo"
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = "com.jasper.structural.proxy.dynamic.cglib.MainDemo"
}
