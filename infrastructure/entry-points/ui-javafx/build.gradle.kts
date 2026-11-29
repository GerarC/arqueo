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
    implementation(project(":libs:ui-kit"))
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
