plugins {
    id("arqueo.javafx-conventions")
}

// The contract of the plugin contributions that only make sense on the desktop frontend (views drawn with JavaFX).
// It adds JavaFX types to the plugin contract, so it lives apart from the frontend-neutral plugin-api module.
dependencies {
    api(project(":libs:plugin-api"))
}

// Left out of the coverage numbers (see the root build): no agent and no report for this module.
tasks.withType<JacocoReport>().configureEach { enabled = false }
tasks.withType<Test>().configureEach { extensions.configure<JacocoTaskExtension> { isEnabled = false } }

dependencies {
    testImplementation(libs.archunit)
}
