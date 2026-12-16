plugins {
    id("arqueo.javafx-conventions")
}

// The window: MainWindow, the frame (top bar, side panels, view switcher, palette) and the demo data. The parts it shows
// live in sibling modules (workbench, importing, keybinding, plugins, settings) on top of ui-core.
group = "io.github.gerarc.arqueo.entrypoints"
base.archivesName = "ui-shell"

dependencies {
    implementation(project(":features:account:api"))
    implementation(project(":features:analytics:api"))
    implementation(project(":features:coverage:api"))
    implementation(project(":features:data:api"))
    implementation(project(":features:export:api"))
    implementation(project(":features:importing:api"))
    implementation(project(":features:keybinding:api"))
    implementation(project(":features:movement:api"))
    implementation(project(":features:plugin:api"))
    implementation(project(":features:shared:api"))
    implementation(project(":features:statement:api"))
    implementation(project(":infrastructure:entry-points:javafx:ui-core"))
    implementation(project(":infrastructure:entry-points:javafx:ui-importing"))
    implementation(project(":infrastructure:entry-points:javafx:ui-keybinding"))
    implementation(project(":infrastructure:entry-points:javafx:ui-plugins"))
    implementation(project(":infrastructure:entry-points:javafx:ui-settings"))
    implementation(project(":infrastructure:entry-points:javafx:ui-workbench"))
    implementation(project(":libs:plugin-api-ui"))
    implementation(project(":libs:ui-kit"))
    testImplementation(libs.archunit)
}
