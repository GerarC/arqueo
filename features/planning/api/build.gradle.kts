plugins {
    id("arqueo.java-conventions")
}

// Project names repeat (api, plugin): a group per feature keeps the module coordinates unique.
group = "io.github.gerarc.arqueo.features.planning"
base.archivesName = "features-planning-api"

dependencies {
    api(project(":features:analytics:api"))
    api(project(":features:shared:api"))
}
