plugins {
    id("arqueo.java-conventions")
}

// Project names repeat (api, plugin): a group per feature keeps the module coordinates unique.
group = "io.github.gerarc.arqueo.features.plugin"
base.archivesName = "features-plugin-plugin"

dependencies {
    api(project(":features:plugin:api"))
    implementation(project(":kernel:api"))
    implementation(project(":features:shared:api"))
}
