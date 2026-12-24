plugins {
    id("arqueo.java-conventions")
}

// Project names repeat (api, plugin): a group per feature keeps the module coordinates unique.
group = "io.github.gerarc.arqueo.features.extraction"
base.archivesName = "features-extraction-plugin"

dependencies {
    api(project(":features:extraction:api"))
    implementation(project(":features:shared:api"))
}
