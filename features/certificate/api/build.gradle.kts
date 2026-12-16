plugins {
    id("arqueo.java-conventions")
}

// Project names repeat (api, plugin): a group per feature keeps the module coordinates unique.
group = "io.github.gerarc.arqueo.features.certificate"
base.archivesName = "features-certificate-api"

dependencies {
    api(project(":features:extraction:api"))
    api(project(":features:shared:api"))
}
