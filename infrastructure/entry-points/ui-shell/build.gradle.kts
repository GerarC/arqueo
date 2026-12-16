plugins {
    id("arqueo.javafx-conventions")
}

// What every JavaFX view shares: texts and formats (i18n), error and money mapping, the page template of the report
// views. The views themselves are plugins on top of it (ADR 0031); the shell is not a feature.
group = "io.github.gerarc.arqueo.entrypoints"
base.archivesName = "ui-shell"

dependencies {
    api(project(":features:shared:api"))
    api(project(":features:analytics:api"))
    api(project(":features:classification:api"))
    api(project(":libs:ui-kit"))
    implementation(project(":features:account:api"))
    implementation(project(":features:extraction:api"))
    implementation(project(":features:importing:api"))
    implementation(project(":features:movement:api"))
    implementation(project(":features:statement:api"))
    testImplementation(libs.archunit)
}
