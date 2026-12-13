plugins {
    id("java-library-convention")
    id("java-test-convention")
}
dependencies {
    implementation(libs.ttl)
    implementation(libs.jol.core)
}
