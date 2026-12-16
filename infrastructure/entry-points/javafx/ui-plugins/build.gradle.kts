plugins {
    id("arqueo.javafx-conventions")
}

// The plugin manager screens, the plugin view host and the widgets panel.
group = "io.github.gerarc.arqueo.entrypoints"
base.archivesName = "ui-plugins"

dependencies {
    implementation(project(":features:data:api"))
    implementation(project(":features:importing:api"))
    implementation(project(":features:plugin:api"))
    implementation(project(":features:shared:api"))
    implementation(project(":infrastructure:entry-points:javafx:ui-core"))
    implementation(project(":libs:plugin-api"))
    implementation(project(":libs:plugin-api-ui"))
    implementation(project(":libs:ui-kit"))
    testImplementation(libs.archunit)
}
