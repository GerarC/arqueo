plugins {
    id("arqueo.javafx-conventions")
}

// The classification window (rules and categories): an action other parts of the window can run.
group = "io.github.gerarc.arqueo.entrypoints"
base.archivesName = "ui-classification"

dependencies {
    implementation(project(":features:shared:api"))
    implementation(project(":features:classification:api"))
    implementation(project(":features:statement:api"))
    implementation(project(":infrastructure:entry-points:javafx:ui-shell"))
    implementation(project(":libs:ui-kit"))
    testImplementation(libs.archunit)
}
