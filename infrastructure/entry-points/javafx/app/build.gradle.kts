plugins {
    id("arqueo.javafx-conventions")
    application
}

// Entry adapter + composition root: the only module that wires adapters together.
dependencies {
    implementation(project(":features:shared:api"))
    implementation(project(":features:account:api"))
    implementation(project(":features:analytics:api"))
    implementation(project(":features:audit:api"))
    implementation(project(":features:certificate:api"))
    implementation(project(":features:classification:api"))
    implementation(project(":features:coverage:api"))
    implementation(project(":features:data:api"))
    implementation(project(":features:export:api"))
    implementation(project(":features:extraction:api"))
    implementation(project(":features:importing:api"))
    implementation(project(":features:keybinding:api"))
    implementation(project(":features:movement:api"))
    implementation(project(":features:planning:api"))
    implementation(project(":features:plugin:api"))
    implementation(project(":features:portfolio:api"))
    implementation(project(":features:profile:api"))
    implementation(project(":features:statement:api"))
    implementation(project(":features:tax:api"))
    implementation(project(":features:taxentry:api"))
    implementation(project(":features:transfer:api"))
    implementation(project(":features:analytics:plugin"))
    implementation(project(":features:audit:plugin"))
    implementation(project(":features:certificate:plugin"))
    implementation(project(":features:classification:plugin"))
    implementation(project(":features:coverage:plugin"))
    implementation(project(":features:data:plugin"))
    implementation(project(":features:export:plugin"))
    implementation(project(":features:importing:plugin"))
    implementation(project(":features:keybinding:plugin"))
    implementation(project(":features:movement:plugin"))
    implementation(project(":features:planning:plugin"))
    implementation(project(":features:plugin:plugin"))
    implementation(project(":features:portfolio:plugin"))
    implementation(project(":features:profile:plugin"))
    implementation(project(":features:tax:plugin"))
    implementation(project(":features:taxentry:plugin"))
    implementation(project(":features:transfer:plugin"))
    runtimeOnly(project(":features:account:plugin"))
    runtimeOnly(project(":features:statement:plugin"))
    implementation(project(":infrastructure:driven-adapters:pdf-pdfbox"))
    implementation(project(":infrastructure:driven-adapters:persistence-sqlite"))
    implementation(project(":infrastructure:driven-adapters:export"))
    implementation(project(":infrastructure:driven-adapters:secrets"))
    implementation(project(":infrastructure:driven-adapters:tax-parameters"))
    // System plugins found at run time through ServiceLoader (see SystemKernel); the composition does not name them.
    runtimeOnly(project(":infrastructure:driven-adapters:parsers-bancolombia"))
    runtimeOnly(project(":infrastructure:driven-adapters:parsers-accival"))
    runtimeOnly(project(":infrastructure:driven-adapters:parsers-certificate"))
    runtimeOnly(project(":infrastructure:driven-adapters:parsers-nu"))
    implementation(project(":features:shared:plugin"))
    implementation(project(":infrastructure:driven-adapters:plugin-host"))
    implementation(project(":infrastructure:entry-points:plugin-gateway"))
    implementation(project(":libs:plugin-api"))
    implementation(project(":libs:plugin-api-ui"))
    implementation(project(":infrastructure:entry-points:javafx:ui-shell"))
    implementation(project(":infrastructure:entry-points:javafx:ui-core"))
    implementation(project(":infrastructure:entry-points:javafx:ui-workbench"))
    implementation(project(":infrastructure:entry-points:javafx:ui-importing"))
    runtimeOnly(project(":infrastructure:entry-points:javafx:ui-privacy"))
    implementation(project(":infrastructure:entry-points:javafx:ui-keybinding"))
    implementation(project(":infrastructure:entry-points:javafx:ui-plugins"))
    implementation(project(":infrastructure:entry-points:javafx:ui-settings"))
    runtimeOnly(project(":infrastructure:entry-points:javafx:ui-audit"))
    runtimeOnly(project(":infrastructure:entry-points:javafx:ui-classification"))
    runtimeOnly(project(":infrastructure:entry-points:javafx:ui-tax"))
    runtimeOnly(project(":infrastructure:entry-points:javafx:ui-transfers"))
    runtimeOnly(project(":infrastructure:entry-points:javafx:ui-planning"))
    runtimeOnly(project(":infrastructure:entry-points:javafx:ui-profile"))
    runtimeOnly(project(":infrastructure:entry-points:javafx:ui-portfolio"))
    runtimeOnly(project(":infrastructure:entry-points:javafx:ui-recurring"))
    runtimeOnly(project(":infrastructure:entry-points:javafx:ui-behaviour"))
    runtimeOnly(project(":infrastructure:entry-points:javafx:ui-summary"))
    implementation(project(":libs:ui-kit"))
    // Logging backend: the code logs through System.Logger; this is the only module that knows logback.
    implementation(libs.logback.classic)
    runtimeOnly(libs.slf4j.jdk.platform.logging)
    testImplementation(libs.archunit)
    // Test-only: reads the synthetic extraction fixtures of the statement parsers (end-to-end import test).
    testImplementation(project(":tools:fixtures"))
    // Test-only: the detection test checks that no parser claims another institution's document.
    testImplementation(project(":infrastructure:driven-adapters:parsers-bancolombia"))
    testImplementation(project(":infrastructure:driven-adapters:parsers-nu"))
    testImplementation(project(":features:statement:api"))
    testImplementation(project(":features:extraction:api"))
}

application {
    // The launcher is a plain class: starting from an Application subclass fails without the module path.
    mainClass = "io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.ArqueoLauncher"
    // sqlite-jdbc and JavaFX load native libraries; Java 25 warns unless native access is enabled explicitly.
    applicationDefaultJvmArgs = listOf("--enable-native-access=ALL-UNNAMED")
}

tasks.named<JavaExec>("run") {
    javaLauncher = javaToolchains.launcherFor(java.toolchain)
    workingDir = rootProject.projectDir
    standardInput = System.`in`
}

// ---------------------------------------------------------------- distribution (jpackage)
// A self-contained app (own JRE inside), built with the JDK 25 toolchain. jpackage only builds for the OS it runs on,
// so the Windows and Linux packages are built by separate CI jobs (see .github/workflows/package.yml).
//   gradlew :infrastructure:entry-points:javafx:app:jpackageImage      app folder (Arqueo.exe on Windows, bin/Arqueo on Linux)
//   gradlew :infrastructure:entry-points:javafx:app:jpackageInstaller  Windows setup .exe (needs the WiX Toolset 3 on PATH)
val appDisplayName = "Arqueo"
val windowsBuild = System.getProperty("os.name").lowercase().contains("win")

fun registerJpackage(taskName: String, packageType: String, summary: String, extraArgs: List<String>) =
    tasks.register<Exec>(taskName) {
        group = "distribution"
        description = summary
        dependsOn("installDist")
        val libDir = layout.buildDirectory.dir("install/${project.name}/lib")
        val destination = layout.buildDirectory.dir("jpackage/$packageType")
        val launcher = javaToolchains.launcherFor(java.toolchain)
        val appVersion = project.version.toString().substringBefore('-')
        val mainJar = tasks.named<Jar>("jar").flatMap { it.archiveFileName }
        val entryClass = application.mainClass
        val icon = rootProject.layout.projectDirectory
            .file(if (windowsBuild) "packaging/icons/arqueo.ico" else "packaging/icons/arqueo.png")
        doFirst {
            val bin = launcher.get().metadata.installationPath.asFile.resolve("bin")
            val suffix = if (windowsBuild) ".exe" else ""
            val jars = libDir.get().asFile.listFiles { file -> file.name.endsWith(".jar") }!!.map { it.absolutePath }
            // The JRE inside the package only gets the modules the jars need (plus the ones loaded by reflection).
            // The app runs on the class path, so jdeps follows it recursively through every jar of lib/.
            val jdeps = ProcessBuilder(
                listOf(bin.resolve("jdeps$suffix").absolutePath, "-R", "--class-path",
                    jars.joinToString(File.pathSeparator), "--print-module-deps", "--ignore-missing-deps",
                    "--multi-release", "25", libDir.get().asFile.resolve(mainJar.get()).absolutePath))
                .redirectError(ProcessBuilder.Redirect.DISCARD).start()
            val modules = jdeps.inputStream.bufferedReader().readText().trim()
            check(jdeps.waitFor() == 0 && modules.isNotEmpty()) { "jdeps could not list the modules the app needs" }
            // jpackage leaves read-only files, which File.delete() cannot remove on Windows: make them writable first.
            val previous = destination.get().asFile
            previous.walkBottomUp().forEach { it.setWritable(true) }
            check(previous.deleteRecursively()) { "Could not clean $previous: is a previous build of the app running?" }
            executable = bin.resolve("jpackage$suffix").absolutePath
            args(listOf(
                "--type", packageType,
                "--name", appDisplayName,
                "--app-version", appVersion,
                "--vendor", "Arqueo",
                "--description", "Personal bank statements, Colombian income-tax working report and financial profile",
                "--input", libDir.get().asFile.absolutePath,
                "--main-jar", mainJar.get(),
                "--main-class", entryClass.get(),
                "--java-options", "--enable-native-access=ALL-UNNAMED",
                // jdk.localedata: the parsers read amounts and dates with es-CO symbols; without this module the
                // trimmed JRE falls back to the root locale (inverted separators) and every amount is rejected.
                "--add-modules", "$modules,jdk.unsupported,java.prefs,java.logging,jdk.localedata",
                "--icon", icon.asFile.absolutePath,
                "--dest", destination.get().asFile.absolutePath) + extraArgs)
        }
    }

registerJpackage("jpackageImage", "app-image", "Builds the self-contained app folder for this OS.", emptyList())

registerJpackage("jpackageInstaller", "exe", "Builds the Windows setup .exe (per-user install, start menu entry).",
    listOf("--win-menu", "--win-shortcut", "--win-per-user-install", "--win-dir-chooser")).configure {
    onlyIf { windowsBuild }
}
