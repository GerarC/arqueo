plugins {
    `java-library`
    jacoco
}

group = "io.github.gerarc.arqueo"
// The release pipeline passes the version it computed as -PappVersion=0.1.7; local builds are <base>.0-SNAPSHOT.
version = findProperty("appVersion")?.toString() ?: "${findProperty("appVersionBase") ?: "0.1"}.0-SNAPSHOT"

val libs = the<VersionCatalogsExtension>().named("libs")

// Coverage (JaCoCo). Classes with no logic worth measuring are left out of the reports: exceptions, mappers, constant
// holders, view models and row/entity/dto carriers, launchers and wiring. Tests still run for all of them.
// Latest stable on Maven Central at 2026-11-29 (supports Java 25 class files).
jacoco {
    toolVersion = "0.8.16"
}

val coverageExcludes = listOf(
    "**/exception/**",
    "**/*Exception.class",
    "**/mapper/**",
    "**/utils/constants/**",
    "**/viewmodel/**",
    "**/dto/**",
    "**/row/**",
    "**/entity/**",
    "**/composition/**",
    "**/diagnostics/**",
    "**/demo/**",
    "**/*Launcher.class",
    "**/package-info.class",
)

tasks.withType<JacocoReport>().configureEach {
    classDirectories.setFrom(files(classDirectories.files.map { dir -> fileTree(dir) { exclude(coverageExcludes) } }))
    reports {
        xml.required = true
        html.required = true
    }
}

tasks.named<Test>("test") {
    finalizedBy(tasks.named("jacocoTestReport"))
}

tasks.named<JacocoReport>("jacocoTestReport") {
    dependsOn(tasks.named("test"))
}

java {
    // Toolchain: never depend on whichever JDK happens to be on the PATH.
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release = 25
    options.compilerArgs.addAll(listOf("-Xlint:all", "-parameters"))
}

tasks.withType<Javadoc>().configureEach {
    options.encoding = "UTF-8"
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    defaultCharacterEncoding = "UTF-8"
    testLogging {
        events("failed", "skipped")
        showStandardStreams = false
    }
}

dependencies {
    "testImplementation"(platform(libs.findLibrary("junit-bom").get()))
    "testImplementation"("org.junit.jupiter:junit-jupiter")
    "testRuntimeOnly"("org.junit.platform:junit-platform-launcher")
    "testImplementation"(libs.findLibrary("assertj-core").get())
}
