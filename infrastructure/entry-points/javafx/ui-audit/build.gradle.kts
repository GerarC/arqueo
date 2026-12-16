plugins {
    id("arqueo.javafx-conventions")
}

// The Documents, Reconciliation and Audit views as a UI plugin: it asks the kernel for the audit report service and
// contributes its views to the window (extension point ui.module). It never sees another UI plugin.
group = "io.github.gerarc.arqueo.entrypoints"
base.archivesName = "ui-audit"

dependencies {
    implementation(project(":features:shared:api"))
    implementation(project(":features:audit:api"))
    implementation(project(":features:importing:api"))
    implementation(project(":infrastructure:entry-points:javafx:ui-shell"))
    implementation(project(":libs:ui-kit"))
    testImplementation(libs.archunit)
}
