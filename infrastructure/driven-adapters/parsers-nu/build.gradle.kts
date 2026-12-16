plugins {
    id("arqueo.java-conventions")
}

// System plugin "parsers-nu": the Nu account and card statement parsers, contributed to the statements plugin.
dependencies {
    implementation(project(":features:account:api"))
    implementation(project(":features:extraction:api"))
    implementation(project(":features:statement:api"))
    implementation(project(":libs:kernel-api"))
    implementation(project(":shared-kernel"))
    testImplementation(project(":tools:fixtures"))
    testImplementation(libs.archunit)
}
