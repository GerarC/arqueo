plugins {
    id("arqueo.java-conventions")
}

// Project names repeat (api, plugin): a group per feature keeps the module coordinates unique.
group = "io.github.gerarc.arqueo.features.tax"
base.archivesName = "features-tax-plugin"

dependencies {
    api(project(":features:tax:api"))
    implementation(project(":features:account:api"))
    implementation(project(":features:analytics:api"))
    implementation(project(":features:certificate:api"))
    implementation(project(":features:statement:api"))
    implementation(project(":features:taxentry:api"))
    implementation(project(":kernel:api"))
    implementation(project(":features:shared:api"))
}
