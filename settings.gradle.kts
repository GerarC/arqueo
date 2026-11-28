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

include(
    "domain",
    "application",
    "infrastructure:pdf-pdfbox",
    "infrastructure:statement-parsers",
    "infrastructure:persistence-sqlite",
    "infrastructure:secrets",
    "infrastructure:export",
    "infrastructure:ui-javafx",
)
