plugins {
    id("arqueo.java-conventions")
}

// Loads plugin JARs from a folder. Desktop-only: a web server never runs third-party JARs.
dependencies {
    implementation(project(":features:account:api"))
    implementation(project(":features:classification:api"))
    implementation(project(":features:data:api"))
    implementation(project(":features:extraction:api"))
    implementation(project(":features:importing:api"))
    implementation(project(":features:keybinding:api"))
    implementation(project(":features:planning:api"))
    implementation(project(":features:plugin:api"))
    implementation(project(":features:statement:api"))
    implementation(project(":features:shared:api"))
    implementation(project(":libs:plugin-api"))
    implementation(project(":libs:plugin-runner"))
    // Test-only: a plugin with a view loads a class of the JavaFX extension of the contract.
    testImplementation(project(":libs:plugin-api-ui"))
}
