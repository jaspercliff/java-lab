
plugins {
    id("java-library-convention")
}

dependencies {
    implementation(project(":spiDemo:storage-api"))
    implementation(project(":spiDemo:storage-minio"))
    implementation(project(":spiDemo:storage-rustfs"))
}