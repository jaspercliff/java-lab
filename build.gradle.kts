plugins {
    // java-library：对外可被依赖的库，提供 api / implementation 依赖边界
    `java-library`
}

repositories {
    // Use Maven Central for resolving dependencies.
    mavenCentral()
}

// 对外发布的 starter 必须自包含，不能把 java-lab 内部实验模块 base 带进 POM
val publishedStarterPaths = setOf(":spring-boot-third:common-trace-spring-boot-starter")

subprojects {
    if (project.path != ":base" && project.path !in publishedStarterPaths) {
        plugins.withId("java-library") {
            dependencies {
                add("implementation", project(":base"))
            }
        }
    }
}

dependencies {
    // Use JUnit Jupiter for testing.
//    testImplementation(libs.junit.jupiter)
//
//    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
//
//    // This dependency is used by the application.
//    implementation(libs.guava)
}

// Apply a specific Java toolchain to ease working on different environments.
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

tasks.named<Test>("test") {
    // Use JUnit Platform for unit tests.
    useJUnitPlatform()
}

// Spring 以前有额外的参数名发现机制，现在新版本更加依赖编译时保留参数名称了
allprojects {
    tasks.withType<JavaCompile>().configureEach {
        options.compilerArgs.add("-parameters")
    }
}

// 上面的 -parameters 只对 Gradle 的 javac 生效；Eclipse/Buildship 用 ECJ 编译到 bin/，
// 需要同步开启 methodParameters，否则在 Eclipse 里运行仍会报参数名不可用。
// jdt 模型由 Eclipse 插件在 JavaBasePlugin 应用后才创建，因此需要等 JavaBasePlugin 就绪再配置
allprojects {
    plugins.withId("eclipse") {
        plugins.withType<JavaBasePlugin> {
            extensions.configure<org.gradle.plugins.ide.eclipse.model.EclipseModel> {
                jdt.file.withProperties {
                    setProperty("org.eclipse.jdt.core.compiler.codegen.methodParameters", "generate")
                }
            }
        }
    }
}
