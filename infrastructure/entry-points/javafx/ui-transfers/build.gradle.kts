plugins {
    id("arqueo.javafx-conventions")
}

// The internal transfers window: an action other parts of the window can run.
group = "io.github.gerarc.arqueo.entrypoints"
base.archivesName = "ui-transfers"

dependencies {
    implementation(project(":features:shared:api"))
    implementation(project(":features:transfer:api"))
    implementation(project(":infrastructure:entry-points:javafx:ui-shell"))
    implementation(project(":libs:ui-kit"))
    testImplementation(libs.archunit)
}
