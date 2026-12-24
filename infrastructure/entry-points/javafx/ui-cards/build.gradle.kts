plugins {
    id("arqueo.javafx-conventions")
}

// The Cards view as a UI plugin.
group = "io.github.gerarc.arqueo.entrypoints"
base.archivesName = "ui-cards"

dependencies {
    implementation(project(":features:shared:api"))
    implementation(project(":features:account:api"))
    implementation(project(":features:analytics:api"))
    implementation(project(":infrastructure:entry-points:javafx:ui-core"))
    implementation(project(":libs:ui-kit"))
    testImplementation(libs.archunit)
}
