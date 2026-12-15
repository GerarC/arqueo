plugins {
    id("arqueo.javafx-conventions")
    application
}

// Entry adapter + composition root: the only module that wires adapters together.
dependencies {
    implementation(project(":domain"))
    implementation(project(":application"))
    implementation(project(":infrastructure:driven-adapters:pdf-pdfbox"))
    implementation(project(":infrastructure:driven-adapters:persistence-sqlite"))
    implementation(project(":infrastructure:driven-adapters:export"))
    implementation(project(":infrastructure:driven-adapters:secrets"))
    implementation(project(":infrastructure:driven-adapters:tax-parameters"))
    implementation(project(":infrastructure:driven-adapters:statement-parsers"))
    implementation(project(":infrastructure:driven-adapters:plugin-host"))
    implementation(project(":libs:plugin-api"))
    implementation(project(":libs:plugin-api-ui"))
    implementation(project(":libs:ui-kit"))
    // Logging backend (ADR 0028): the code logs through System.Logger; this is the only module that knows logback.
    implementation(libs.logback.classic)
    runtimeOnly(libs.slf4j.jdk.platform.logging)
    testImplementation(libs.archunit)
    // Test-only: reads the synthetic extraction fixtures of the statement parsers (end-to-end import test).
    testImplementation(project(":tools:fixtures"))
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

// Phase 1 diagnostic: prints the lines of a PDF with word coordinates.
// Usage: gradlew :infrastructure:entry-points:ui-javafx:extractionDiagnostic --args="path/to/file.pdf --page 2"
// The PDF password comes from the FINANCIAL_PDF_PASSWORD environment variable (never from a file).
tasks.register<JavaExec>("extractionDiagnostic") {
    group = "diagnostics"
    description = "Prints the lines of a PDF with the coordinates of each word."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass = "io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.diagnostics.PdfExtractionDiagnostic"
    // Relative paths in --args are resolved from the repository root.
    workingDir = rootProject.projectDir
    standardInput = System.`in`
    javaLauncher = javaToolchains.launcherFor(java.toolchain)
}

// Phase 2 diagnostic: extracts a PDF, picks the parser strategy, parses it and prints the reconciliation outcome.
// Usage: gradlew :infrastructure:entry-points:ui-javafx:statementDiagnostic --args="path/to/file.pdf"
// Prints no descriptions or personal data. The password comes from FINANCIAL_PDF_PASSWORD (never from a file).
tasks.register<JavaExec>("statementDiagnostic") {
    group = "diagnostics"
    description = "Parses a PDF with the matching parser strategy and prints the reconciliation outcome."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass = "io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.diagnostics.StatementDiagnostic"
    workingDir = rootProject.projectDir
    standardInput = System.`in`
    javaLauncher = javaToolchains.launcherFor(java.toolchain)
}

// Phase 4 diagnostic: imports PDFs into the local database and prints the outcome and the coverage report.
// Usage: gradlew :infrastructure:entry-points:ui-javafx:importDiagnostic --args="[--db file] [--prompt] path..."
// Prints no file names, descriptions or amounts. The password comes from FINANCIAL_PDF_PASSWORD (or --prompt).
tasks.register<JavaExec>("importDiagnostic") {
    group = "diagnostics"
    description = "Imports PDFs into the local database and prints the outcome and the coverage report."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass = "io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.diagnostics.ImportDiagnostic"
    workingDir = rootProject.projectDir
    standardInput = System.`in`
    javaLauncher = javaToolchains.launcherFor(java.toolchain)
    // sqlite-jdbc loads a native library; Java 25 warns unless native access is enabled explicitly.
    jvmArgs("--enable-native-access=ALL-UNNAMED")
}

// ---------------------------------------------------------------- distribution (jpackage)
// A self-contained app (own JRE inside), built with the JDK 25 toolchain. jpackage only builds for the OS it runs on,
// so the Windows and Linux packages are built by separate CI jobs (see .github/workflows/package.yml).
//   gradlew :infrastructure:entry-points:ui-javafx:jpackageImage      app folder (Arqueo.exe on Windows, bin/Arqueo on Linux)
//   gradlew :infrastructure:entry-points:ui-javafx:jpackageInstaller  Windows setup .exe (needs the WiX Toolset 3 on PATH)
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
