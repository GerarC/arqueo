plugins {
    id("arqueo.javafx-conventions")
}

// The Behaviour view as a UI plugin.
group = "io.github.gerarc.arqueo.entrypoints"
base.archivesName = "ui-behaviour"

dependencies {
    implementation(project(":features:shared:api"))
    implementation(project(":features:analytics:api"))
    implementation(project(":infrastructure:entry-points:javafx:ui-shell"))
    implementation(project(":libs:ui-kit"))
    testImplementation(libs.archunit)
}
