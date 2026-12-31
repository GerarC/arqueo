plugins {
    id("arqueo.javafx-conventions")
}

// The Summary view as a UI plugin: it asks the kernel for the analytics report and contributes its view to the window.
group = "io.github.gerarc.arqueo.entrypoints"
base.archivesName = "ui-summary"

dependencies {
    implementation(project(":features:account:api"))
    implementation(project(":features:shared:api"))
    implementation(project(":features:analytics:api"))
    implementation(project(":features:coverage:api"))
    implementation(project(":features:profile:api"))
    implementation(project(":infrastructure:entry-points:javafx:ui-core"))
    implementation(project(":libs:ui-kit"))
    testImplementation(libs.archunit)
}
