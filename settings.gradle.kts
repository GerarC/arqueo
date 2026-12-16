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
    "infrastructure:driven-adapters:pdf-pdfbox",
    "infrastructure:driven-adapters:statement-parsers",
    "infrastructure:driven-adapters:parsers-nu",
    "infrastructure:driven-adapters:plugin-host",
    "infrastructure:driven-adapters:persistence-sqlite",
    "infrastructure:driven-adapters:secrets",
    "infrastructure:driven-adapters:tax-parameters",
    "infrastructure:driven-adapters:export",
    "infrastructure:entry-points:javafx",
    "infrastructure:entry-points:plugin-gateway",
    "libs:ui-kit",
    "libs:kernel-api",
    "libs:kernel",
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
