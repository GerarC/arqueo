plugins {
    id("arqueo.java-conventions")
}

// Development tools, not part of the application: each diagnostic is its own small composition root that wires the
// adapters it needs (through the desktop composition where it imports), so it never ships with the app.
dependencies {
    implementation(project(":features:account:api"))
    implementation(project(":features:analytics:api"))
    implementation(project(":features:classification:api"))
    implementation(project(":features:coverage:api"))
    implementation(project(":features:extraction:api"))
    implementation(project(":features:importing:api"))
    implementation(project(":features:portfolio:api"))
    implementation(project(":features:statement:api"))
    implementation(project(":features:transfer:api"))
    implementation(project(":features:shared:api"))
    implementation(project(":features:importing:plugin"))
    implementation(project(":features:extraction:plugin"))
    implementation(project(":features:statement:plugin"))
    implementation(project(":infrastructure:driven-adapters:pdf-pdfbox"))
    implementation(project(":infrastructure:driven-adapters:secrets"))
    implementation(project(":infrastructure:entry-points:javafx:app"))
    implementation(project(":infrastructure:entry-points:javafx:ui-shell"))
    implementation(project(":infrastructure:entry-points:javafx:ui-core"))
    implementation(project(":infrastructure:entry-points:javafx:ui-workbench"))
    implementation(project(":infrastructure:entry-points:javafx:ui-importing"))
    implementation(project(":infrastructure:entry-points:javafx:ui-keybinding"))
    implementation(project(":infrastructure:entry-points:javafx:ui-plugins"))
    implementation(project(":infrastructure:entry-points:javafx:ui-settings"))
}

// Phase 1 diagnostic: prints the lines of a PDF with word coordinates.
// Usage: gradlew :tools:diagnostics:extractionDiagnostic --args="path/to/file.pdf --page 2"
// The PDF password comes from the FINANCIAL_PDF_PASSWORD environment variable (never from a file).
tasks.register<JavaExec>("extractionDiagnostic") {
    group = "diagnostics"
    description = "Prints the lines of a PDF with the coordinates of each word."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass = "io.github.gerarc.arqueo.tools.diagnostics.PdfExtractionDiagnostic"
    // Relative paths in --args are resolved from the repository root.
    workingDir = rootProject.projectDir
    standardInput = System.`in`
    javaLauncher = javaToolchains.launcherFor(java.toolchain)
}

// Phase 2 diagnostic: extracts a PDF, picks the parser strategy, parses it and prints the reconciliation outcome.
// Usage: gradlew :tools:diagnostics:statementDiagnostic --args="path/to/file.pdf"
// Prints no descriptions or personal data. The password comes from FINANCIAL_PDF_PASSWORD (never from a file).
tasks.register<JavaExec>("statementDiagnostic") {
    group = "diagnostics"
    description = "Parses a PDF with the matching parser strategy and prints the reconciliation outcome."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass = "io.github.gerarc.arqueo.tools.diagnostics.StatementDiagnostic"
    workingDir = rootProject.projectDir
    standardInput = System.`in`
    javaLauncher = javaToolchains.launcherFor(java.toolchain)
}

// Phase 4 diagnostic: imports PDFs into the local database and prints the outcome and the coverage report.
// Usage: gradlew :tools:diagnostics:importDiagnostic --args="[--db file] [--prompt] path..."
// Prints no file names, descriptions or amounts. The password comes from FINANCIAL_PDF_PASSWORD (or --prompt).
tasks.register<JavaExec>("importDiagnostic") {
    group = "diagnostics"
    description = "Imports PDFs into the local database and prints the outcome and the coverage report."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass = "io.github.gerarc.arqueo.tools.diagnostics.ImportDiagnostic"
    workingDir = rootProject.projectDir
    standardInput = System.`in`
    javaLauncher = javaToolchains.launcherFor(java.toolchain)
    // sqlite-jdbc loads a native library; Java 25 warns unless native access is enabled explicitly.
    jvmArgs("--enable-native-access=ALL-UNNAMED")
}

// Left out of the coverage numbers (see the root build): no agent and no report for this module.
tasks.withType<JacocoReport>().configureEach { enabled = false }
tasks.withType<Test>().configureEach { extensions.configure<JacocoTaskExtension> { isEnabled = false } }
