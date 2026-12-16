plugins {
    id("arqueo.java-conventions")
}

dependencies {
    implementation(project(":domain"))
    implementation(libs.sqlite.jdbc)
    implementation(libs.jdbi.core)
    testImplementation(libs.archunit)
}

// sqlite-jdbc loads a native library; Java 25 warns unless native access is enabled explicitly.
tasks.withType<Test>().configureEach {
    jvmArgs("--enable-native-access=ALL-UNNAMED")
}
