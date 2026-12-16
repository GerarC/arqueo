plugins {
    id("arqueo.javafx-conventions")
}

// The Portfolio view as a UI plugin: what is held at the brokers.
group = "io.github.gerarc.arqueo.entrypoints"
base.archivesName = "ui-portfolio"

dependencies {
    implementation(project(":features:shared:api"))
    implementation(project(":features:portfolio:api"))
    implementation(project(":infrastructure:entry-points:javafx:ui-core"))
    implementation(project(":libs:ui-kit"))
    testImplementation(libs.archunit)
}
