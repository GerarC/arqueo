plugins {
    id("arqueo.java-conventions")
}

// System plugin "parsers-certificate": the Form 220 income certificate parser, provided as a service.
dependencies {
    implementation(project(":features:certificate:api"))
    implementation(project(":features:extraction:api"))
    implementation(project(":features:shared:api"))
    testImplementation(libs.archunit)
}
