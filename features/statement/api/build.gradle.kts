plugins {
    id("arqueo.java-conventions")
}

// Project names repeat (api, plugin): a group per feature keeps the module coordinates unique.
group = "io.github.gerarc.arqueo.features.statement"
base.archivesName = "features-statement-api"

dependencies {
    api(project(":features:account:api"))
    api(project(":features:extraction:api"))
    api(project(":kernel:api"))
    api(project(":features:shared:api"))
}
