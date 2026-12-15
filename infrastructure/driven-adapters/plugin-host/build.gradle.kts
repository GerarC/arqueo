plugins {
    id("arqueo.java-conventions")
}

// Loads plugin JARs from a folder. Desktop-only: a web server never runs third-party JARs.
dependencies {
    implementation(project(":domain"))
    implementation(project(":libs:plugin-api"))
}
