plugins {
    id("arqueo.java-conventions")
}

// Project names repeat (api, plugin): a group per feature keeps the module coordinates unique.
group = "io.github.gerarc.arqueo.features.export"
base.archivesName = "features-export-plugin"

dependencies {
    api(project(":features:export:api"))
}
