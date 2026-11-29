plugins {
    id("arqueo.java-conventions")
}

val libs = the<VersionCatalogsExtension>().named("libs")

// JavaFX comes as plain jars with a platform classifier (no OpenJFX Gradle plugin).
val javafxPlatform: String = run {
    val os = System.getProperty("os.name").lowercase()
    val arch = System.getProperty("os.arch").lowercase()
    val aarch64 = arch == "aarch64" || arch == "arm64"
    when {
        os.contains("win") -> "win"
        os.contains("mac") -> if (aarch64) "mac-aarch64" else "mac"
        else -> if (aarch64) "linux-aarch64" else "linux"
    }
}

dependencies {
    listOf("javafx-base", "javafx-graphics", "javafx-controls").forEach { alias ->
        val library = libs.findLibrary(alias).get().get()
        "api"("${library.module}:${library.versionConstraint.requiredVersion}:$javafxPlatform")
    }
    "api"(libs.findLibrary("atlantafx-base").get())
}

tasks.withType<Test>().configureEach {
    // JavaFX and sqlite-jdbc load native libraries; Java 25 warns unless native access is enabled explicitly.
    jvmArgs("--enable-native-access=ALL-UNNAMED")
}
