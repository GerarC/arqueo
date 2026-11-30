plugins {
    id("arqueo.javafx-conventions")
}

// Generic JavaFX component kit: depends only on JavaFX and AtlantaFX, never on an Arqueo module.

// Opens the component gallery. Usage: gradlew :libs:ui-kit:kitDemo [--args="--check-startup"]
tasks.register<JavaExec>("kitDemo") {
    group = "application"
    description = "Opens a window that shows every component of the kit with sample data."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass = "io.github.gerarc.arqueo.uikit.demo.KitDemoLauncher"
    workingDir = rootProject.projectDir
    standardInput = System.`in`
    javaLauncher = javaToolchains.launcherFor(java.toolchain)
    jvmArgs("--enable-native-access=ALL-UNNAMED")
}

// Left out of the coverage numbers (see the root build): no agent and no report for this module.
tasks.withType<JacocoReport>().configureEach { enabled = false }
tasks.withType<Test>().configureEach { extensions.configure<JacocoTaskExtension> { isEnabled = false } }
