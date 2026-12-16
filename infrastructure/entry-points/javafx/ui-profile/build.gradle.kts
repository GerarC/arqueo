plugins {
    id("arqueo.javafx-conventions")
}

// The Profile view as a UI plugin.
group = "io.github.gerarc.arqueo.entrypoints"
base.archivesName = "ui-profile"

dependencies {
    implementation(project(":features:shared:api"))
    implementation(project(":features:analytics:api"))
    implementation(project(":features:classification:api"))
    implementation(project(":features:profile:api"))
    implementation(project(":infrastructure:entry-points:javafx:ui-shell"))
    implementation(project(":libs:ui-kit"))
    testImplementation(libs.archunit)
}
