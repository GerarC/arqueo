plugins {
    id("arqueo.java-conventions")
}

// Project names repeat (api, plugin): a group per feature keeps the module coordinates unique.
group = "io.github.gerarc.arqueo.features.keybinding"
base.archivesName = "features-keybinding-plugin"

dependencies {
    api(project(":features:keybinding:api"))
    implementation(project(":kernel:api"))
    implementation(project(":features:shared:api"))
}
