plugins {
    id("arqueo.javafx-conventions")
}

// The import bar: choose folders or files, show progress and report the outcome.
group = "io.github.gerarc.arqueo.entrypoints"
base.archivesName = "ui-importing"

dependencies {
    implementation(project(":features:importing:api"))
    implementation(project(":features:coverage:api"))
    implementation(project(":infrastructure:entry-points:javafx:ui-core"))
    implementation(project(":libs:ui-kit"))
    testImplementation(libs.archunit)
}
