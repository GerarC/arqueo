plugins {
    id("arqueo.java-conventions")
}

// System plugin "parsers-accival": the Acciones y Valores unified statement parser, contributed to the statements plugin.
dependencies {
    implementation(project(":features:account:api"))
    implementation(project(":features:extraction:api"))
    implementation(project(":features:statement:api"))
    implementation(project(":features:shared:api"))
    testImplementation(libs.archunit)
}
