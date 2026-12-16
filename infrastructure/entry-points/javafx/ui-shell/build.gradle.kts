plugins {
    id("arqueo.javafx-conventions")
}

// The window: MainWindow, the frame (top bar, side panels, view switcher, palette) and the demo data. The parts it shows
// live in sibling modules (workbench, importing, keybinding, plugins, settings) on top of ui-core.
group = "io.github.gerarc.arqueo.entrypoints"
base.archivesName = "ui-shell"

dependencies {
    implementation(project(":features:analytics:api"))
    implementation(project(":features:shared:api"))
    implementation(project(":infrastructure:entry-points:javafx:ui-core"))
    implementation(project(":libs:ui-kit"))
    testImplementation(libs.archunit)
}
