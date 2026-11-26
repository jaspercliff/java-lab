plugins {
    id("java-library-convention")
}

dependencies {
    api(libs.flyway)
    api(libs.flyway.pg)
    api(libs.postgresql)
}
