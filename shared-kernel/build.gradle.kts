plugins {
    id("arqueo.java-conventions")
}

// Pure value types and helpers every feature API may use (ADR 0031).

// Project names repeat (api, plugin): a group per feature keeps the module coordinates unique.
group = "io.github.gerarc.arqueo"
base.archivesName = "shared-kernel"

dependencies {
    testImplementation(project(":features:account:api"))
}
