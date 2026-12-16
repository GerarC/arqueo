plugins {
    id("arqueo.java-conventions")
}

// Project names repeat (api, plugin): a group per feature keeps the module coordinates unique.
group = "io.github.gerarc.arqueo.features.transfer"
base.archivesName = "features-transfer-api"

dependencies {
    api(project(":features:movement:api"))
    api(project(":features:shared:api"))
}
