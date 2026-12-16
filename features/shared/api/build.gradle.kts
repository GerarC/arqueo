plugins {
    id("arqueo.java-conventions")
}

// The shared domain vocabulary: value types, events and pure helpers every feature API may use (ADR 0031).

// Project names repeat (api, plugin): a group per feature keeps the module coordinates unique.
group = "io.github.gerarc.arqueo.features.shared"
base.archivesName = "features-shared-api"

dependencies {
    testImplementation(project(":features:account:api"))
}
