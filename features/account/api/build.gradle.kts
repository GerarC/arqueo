plugins {
    id("arqueo.java-conventions")
}

// Project names repeat (api, plugin): a group per feature keeps the module coordinates unique.
group = "io.github.gerarc.arqueo.features.account"
base.archivesName = "features-account-api"

dependencies {
    api(project(":features:shared:api"))
}
