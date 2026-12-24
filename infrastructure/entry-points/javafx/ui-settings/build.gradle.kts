plugins {
    id("arqueo.javafx-conventions")
}

// The settings dialog and the privacy toggle.
group = "io.github.gerarc.arqueo.entrypoints"
base.archivesName = "ui-settings"

dependencies {
    implementation(project(":features:shared:api"))
    implementation(project(":features:data:api"))
    implementation(project(":infrastructure:entry-points:javafx:ui-core"))
    implementation(project(":libs:ui-kit"))
    testImplementation(libs.archunit)
}
