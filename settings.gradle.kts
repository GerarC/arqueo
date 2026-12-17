pluginManagement {
    includeBuild("build-logic")
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        mavenCentral()
    }
}

rootProject.name = "arqueo"

// Modules found by folder: a new feature, parser or screen needs only its own folder with a build.gradle.kts, with no
// edit here and none in the application module (which picks them up the same way).
fun foldersWithBuild(parent: String, nameFilter: (String) -> Boolean = { true }): List<File> =
    file(parent).listFiles().orEmpty()
        .filter { it.isDirectory && nameFilter(it.name) && File(it, "build.gradle.kts").exists() }
        .sortedBy { it.name }

val discovered = buildList {
    file("features").listFiles().orEmpty().filter { it.isDirectory }.sortedBy { it.name }.forEach { feature ->
        listOf("api", "plugin").forEach { role ->
            if (File(feature, "$role/build.gradle.kts").exists()) add("features:${feature.name}:$role")
        }
    }
    foldersWithBuild("infrastructure/driven-adapters") { it.startsWith("parsers-") }
        .forEach { add("infrastructure:driven-adapters:${it.name}") }
    foldersWithBuild("infrastructure/entry-points/javafx") { it.startsWith("ui-") }
        .forEach { add("infrastructure:entry-points:javafx:${it.name}") }
}
include(discovered)

include(
    "architecture",
    "infrastructure:driven-adapters:pdf-pdfbox",
    "infrastructure:driven-adapters:plugin-host",
    "infrastructure:driven-adapters:persistence-sqlite",
    "infrastructure:driven-adapters:secrets",
    "infrastructure:driven-adapters:tax-parameters",
    "infrastructure:driven-adapters:export",
    "infrastructure:entry-points:javafx:app",
    "infrastructure:entry-points:plugin-gateway",
    "libs:ui-kit",
    "libs:plugin-api",
    "libs:plugin-runner",
    "libs:plugin-testkit",
    "libs:plugin-api-ui",
    "plugins:example",
    "plugins:theme-forest",
    "plugins:year-gaps",
    "plugins:copy-date",
    "plugins:spending-overview",
    "plugins:file-formats",
    "plugins:budget-watch",
    "plugins:keyword-classifier",
    "tools:fixtures",
    "tools:diagnostics",
)
