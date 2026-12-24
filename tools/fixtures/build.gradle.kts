plugins {
    id("arqueo.java-conventions")
}

// Development tools, not an adapter: reads and writes extraction fixtures and anonymizes them locally.
// It wires the PDF adapters itself (like a composition root) so it can turn a real PDF into a fixture.
dependencies {
    api(project(":features:extraction:api"))
    // The password loop for protected PDFs, the same one the import uses.
    implementation(project(":features:importing:plugin"))
    implementation(project(":features:extraction:plugin"))
    implementation(project(":features:statement:plugin"))
    api(libs.jackson.databind)
    implementation(project(":infrastructure:driven-adapters:pdf-pdfbox"))
    implementation(project(":infrastructure:driven-adapters:secrets"))
}

// Usage: gradlew :tools:fixtures:anonymizeFixture --args="local-examples/file.pdf [--terms FILE] [--out FILE]
//        [--hide-originals] [--allow-outside]"
// The PDF password comes from the FINANCIAL_PDF_PASSWORD environment variable (never from a file).
tasks.register<JavaExec>("anonymizeFixture") {
    group = "diagnostics"
    description = "Turns a real PDF into an anonymized extraction fixture (JSON) for LOCAL use."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass = "io.github.gerarc.arqueo.tools.fixtures.AnonymizeFixtureTool"
    // Relative paths in --args are resolved from the repository root.
    workingDir = rootProject.projectDir
    standardInput = System.`in`
    javaLauncher = javaToolchains.launcherFor(java.toolchain)
}

// Left out of the coverage numbers (see the root build): no agent and no report for this module.
tasks.withType<JacocoReport>().configureEach { enabled = false }
tasks.withType<Test>().configureEach { extensions.configure<JacocoTaskExtension> { isEnabled = false } }
