plugins {
    id("arqueo.java-conventions")
}

// System plugin "parsers-nu": the Nu account and card statement parsers, contributed to the statements plugin.
dependencies {
    implementation(project(":domain"))
    implementation(project(":libs:kernel-api"))
    testImplementation(project(":tools:fixtures"))
    testImplementation(libs.archunit)
}
