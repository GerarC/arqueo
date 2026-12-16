plugins {
    id("arqueo.java-conventions")
}

// System plugin "parsers-bancolombia": the Bancolombia savings, card and fund statement parsers, contributed to the
// statements plugin.
dependencies {
    implementation(project(":features:account:api"))
    implementation(project(":features:extraction:api"))
    implementation(project(":features:statement:api"))
    implementation(project(":features:shared:api"))
    testImplementation(project(":tools:fixtures"))
    testImplementation(libs.archunit)
}
