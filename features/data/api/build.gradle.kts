plugins {
    id("arqueo.java-conventions")
}

// Project names repeat (api, plugin): a group per feature keeps the module coordinates unique.
group = "io.github.gerarc.arqueo.features.data"
base.archivesName = "features-data-api"

dependencies {
    api(project(":libs:kernel-api"))
    api(project(":shared-kernel"))
}
