plugins {
    id("arqueo.java-conventions")
}

// Entry adapter + composition root: the only module that wires adapters together.
dependencies {
    implementation(project(":domain"))
    implementation(project(":application"))
    implementation(project(":infrastructure:driven-adapters:pdf-pdfbox"))
    implementation(project(":infrastructure:driven-adapters:secrets"))
    implementation(project(":infrastructure:driven-adapters:statement-parsers"))
    testImplementation(libs.archunit)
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
