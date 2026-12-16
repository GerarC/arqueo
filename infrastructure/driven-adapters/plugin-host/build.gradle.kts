plugins {
    id("arqueo.java-conventions")
}

// Loads plugin JARs from a folder. Desktop-only: a web server never runs third-party JARs.
dependencies {
    implementation(project(":domain"))
    implementation(project(":libs:plugin-api"))
    implementation(project(":libs:plugin-runner"))
    // Test-only: a plugin with a view loads a class of the JavaFX extension of the contract.
    testImplementation(project(":libs:plugin-api-ui"))
}
