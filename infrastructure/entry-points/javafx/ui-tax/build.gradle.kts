plugins {
    id("arqueo.javafx-conventions")
}

// The tax working report window: an action other parts of the window can run.
group = "io.github.gerarc.arqueo.entrypoints"
base.archivesName = "ui-tax"

dependencies {
    implementation(project(":features:shared:api"))
    implementation(project(":features:certificate:api"))
    implementation(project(":features:export:api"))
    implementation(project(":features:tax:api"))
    implementation(project(":features:taxentry:api"))
    implementation(project(":infrastructure:entry-points:javafx:ui-shell"))
    implementation(project(":libs:ui-kit"))
    testImplementation(libs.archunit)
}
