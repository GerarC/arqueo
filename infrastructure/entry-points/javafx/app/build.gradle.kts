plugins {
    id("arqueo.javafx-conventions")
    application
}

// Entry adapter + composition root: the only module that wires adapters together.
//
// Every feature, parser and screen module is picked up by its path, so adding one needs no edit here (settings.gradle.kts
// finds the folders the same way). The plugins are found at run time through ServiceLoader (see SystemKernel).
val featureApis = Regex(":features:[^:]+:api")
val systemPlugins = listOf(
    Regex(":features:[^:]+:plugin"),
    Regex(":infrastructure:driven-adapters:parsers-[^:]+"),
    Regex(":infrastructure:entry-points:javafx:ui-[^:]+"),
)

dependencies {
    rootProject.subprojects.forEach { module ->
        if (featureApis.matches(module.path)) implementation(module)
        if (systemPlugins.any { it.matches(module.path) }) runtimeOnly(module)
    }
    implementation(project(":infrastructure:driven-adapters:pdf-pdfbox"))
    implementation(project(":infrastructure:driven-adapters:persistence-sqlite"))
    implementation(project(":infrastructure:driven-adapters:export"))
    implementation(project(":infrastructure:driven-adapters:secrets"))
    implementation(project(":infrastructure:driven-adapters:tax-parameters"))
    implementation(project(":infrastructure:driven-adapters:plugin-host"))
    implementation(project(":infrastructure:entry-points:plugin-gateway"))
    implementation(project(":libs:plugin-api"))
    implementation(project(":libs:plugin-api-ui"))
    implementation(project(":features:shared:plugin"))
    // Feature plugins whose use cases the composition root still hands to the host and the user-plugin runtime.
    implementation(project(":features:data:plugin"))
    implementation(project(":features:export:plugin"))
    implementation(project(":features:importing:plugin"))
    implementation(project(":features:keybinding:plugin"))
    implementation(project(":features:planning:plugin"))
    implementation(project(":features:plugin:plugin"))
    implementation(project(":features:statement:plugin"))
    // The window frame and the UI modules the application itself builds with; every other screen is a plugin picked up above.
    implementation(project(":infrastructure:entry-points:javafx:ui-shell"))
    implementation(project(":infrastructure:entry-points:javafx:ui-core"))
    implementation(project(":infrastructure:entry-points:javafx:ui-workbench"))
    implementation(project(":infrastructure:entry-points:javafx:ui-importing"))
    implementation(project(":infrastructure:entry-points:javafx:ui-keybinding"))
    implementation(project(":infrastructure:entry-points:javafx:ui-plugins"))
    implementation(project(":infrastructure:entry-points:javafx:ui-settings"))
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
    testImplementation(project(":features:coverage:plugin"))
    testImplementation(project(":features:statement:api"))
    testImplementation(project(":features:extraction:api"))
    testImplementation(project(":features:extraction:plugin"))
}

application {
    // The launcher is a plain class: starting from an Application subclass fails without the module path.
    mainClass = "io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.ArqueoLauncher"
    // sqlite-jdbc and JavaFX load native libraries; Java 25 warns unless native access is enabled explicitly.
    applicationDefaultJvmArgs = listOf("--enable-native-access=ALL-UNNAMED")
}

// JavaFX goes on the module path: loaded from the class path it warns "Unsupported JavaFX configuration" on every start.
// Everything else stays on the class path. Native access is granted to the module that now loads the native libraries.
val javafxModules = "javafx.controls"
val javafxNativeAccess = "--enable-native-access=ALL-UNNAMED,javafx.graphics"
fun isJavafxJar(file: File) = file.name.startsWith("javafx-")

tasks.named<JavaExec>("run") {
    val runtime = sourceSets.main.get().runtimeClasspath
    classpath = runtime.filter { !isJavafxJar(it) }
    val javafxJars = runtime.filter { isJavafxJar(it) }
    jvmArgumentProviders.add(CommandLineArgumentProvider {
        listOf("--module-path", javafxJars.asPath, "--add-modules", javafxModules, javafxNativeAccess)
    })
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

// The jars jpackage packs: the same as installDist, with the JavaFX ones in a folder of their own for the module path.
val jpackageInput = tasks.register<Sync>("jpackageInput") {
    from(tasks.named<Sync>("installDist").map { it.destinationDir.resolve("lib") })
    eachFile { if (isJavafxJar(file)) relativePath = relativePath.prepend("javafx") }
    into(layout.buildDirectory.dir("jpackage-input"))
}

fun registerJpackage(taskName: String, packageType: String, summary: String, extraArgs: List<String>) =
    tasks.register<Exec>(taskName) {
        group = "distribution"
        description = summary
        dependsOn("installDist", jpackageInput)
        val inputDir = layout.buildDirectory.dir("jpackage-input")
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
                "--input", inputDir.get().asFile.absolutePath,
                "--main-jar", mainJar.get(),
                "--main-class", entryClass.get(),
                "--java-options", javafxNativeAccess,
                // $APPDIR is replaced by the launcher with the folder of the jars.
                "--java-options", "--module-path=\$APPDIR/javafx",
                "--java-options", "--add-modules=$javafxModules",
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
