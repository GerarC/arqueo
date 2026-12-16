plugins {
    id("arqueo.java-conventions")
}

// Project names repeat (api, plugin): a group per feature keeps the module coordinates unique.
group = "io.github.gerarc.arqueo.features.classification"
base.archivesName = "features-classification-api"

dependencies {
    api(project(":features:account:api"))
    api(project(":features:statement:api"))
    api(project(":features:shared:api"))
}
