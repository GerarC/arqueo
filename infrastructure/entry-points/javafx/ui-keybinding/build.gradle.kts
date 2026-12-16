plugins {
    id("arqueo.javafx-conventions")
}

// The keyboard shortcut editor and the shortcut keys.
group = "io.github.gerarc.arqueo.entrypoints"
base.archivesName = "ui-keybinding"

dependencies {
    implementation(project(":features:keybinding:api"))
    implementation(project(":infrastructure:entry-points:javafx:ui-core"))
    testImplementation(libs.archunit)
}
