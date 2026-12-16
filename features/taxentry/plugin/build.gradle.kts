plugins {
    id("arqueo.java-conventions")
}

// Project names repeat (api, plugin): a group per feature keeps the module coordinates unique.
group = "io.github.gerarc.arqueo.features.taxentry"
base.archivesName = "features-taxentry-plugin"

dependencies {
    api(project(":features:taxentry:api"))
    implementation(project(":features:coverage:api"))
    implementation(project(":features:data:api"))
    implementation(project(":kernel:api"))
    implementation(project(":features:shared:api"))
}
