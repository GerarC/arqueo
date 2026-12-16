plugins {
    id("arqueo.java-conventions")
}

dependencies {
    implementation(project(":features:account:api"))
    implementation(project(":features:certificate:api"))
    implementation(project(":features:extraction:api"))
    implementation(project(":features:statement:api"))
    implementation(project(":kernel:api"))
    implementation(project(":features:shared:api"))
    testImplementation(project(":tools:fixtures"))
    // Test-only: the detection test checks that no parser claims another institution's document, Nu's included.
    testImplementation(project(":infrastructure:driven-adapters:parsers-nu"))
    testImplementation(libs.archunit)
}
