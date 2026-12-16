plugins {
    id("arqueo.java-conventions")
}

// Project names repeat (api, plugin): a group per feature keeps the module coordinates unique.
group = "io.github.gerarc.arqueo.features.analytics"
base.archivesName = "features-analytics-plugin"

dependencies {
    api(project(":features:analytics:api"))
    implementation(project(":features:account:api"))
    implementation(project(":features:coverage:api"))
    implementation(project(":features:data:api"))
    implementation(project(":features:statement:api"))
    implementation(project(":kernel:api"))
    implementation(project(":features:shared:api"))
}
