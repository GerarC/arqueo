plugins {
    id("arqueo.java-conventions")
}

// Project names repeat (api, plugin): a group per feature keeps the module coordinates unique.
group = "io.github.gerarc.arqueo.features.tax"
base.archivesName = "features-tax-api"

dependencies {
    api(project(":features:taxentry:api"))
    api(project(":features:shared:api"))
}
