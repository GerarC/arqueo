plugins {
    id("arqueo.java-conventions")
}

dependencies {
    implementation(project(":domain"))
    testImplementation(project(":tools:fixtures"))
    // Test-only: the detection test checks that no parser claims another institution's document, Nu's included.
    testImplementation(project(":infrastructure:driven-adapters:parsers-nu"))
    testImplementation(libs.archunit)
}
