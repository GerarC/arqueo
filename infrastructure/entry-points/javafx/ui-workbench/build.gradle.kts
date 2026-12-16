plugins {
    id("arqueo.javafx-conventions")
}

// The accounts workbench: navigation, filters, movement lists, balance chart, inspector and overview.
group = "io.github.gerarc.arqueo.entrypoints"
base.archivesName = "ui-workbench"

dependencies {
    implementation(project(":features:account:api"))
    implementation(project(":features:analytics:api"))
    implementation(project(":features:coverage:api"))
    implementation(project(":features:export:api"))
    implementation(project(":features:importing:api"))
    implementation(project(":features:movement:api"))
    implementation(project(":features:movement:plugin"))
    implementation(project(":features:shared:api"))
    implementation(project(":features:statement:api"))
    implementation(project(":infrastructure:entry-points:javafx:ui-core"))
    implementation(project(":libs:ui-kit"))
    testImplementation(libs.archunit)
}
