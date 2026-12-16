plugins {
    id("arqueo.javafx-conventions")
}

// The privacy mode: a toggle in the top bar that blurs the amounts on screen, with its card in Settings.
group = "io.github.gerarc.arqueo.entrypoints"
base.archivesName = "ui-privacy"

dependencies {
    implementation(project(":features:shared:api"))
    implementation(project(":infrastructure:entry-points:javafx:ui-core"))
    implementation(project(":libs:ui-kit"))
    testImplementation(libs.archunit)
}
