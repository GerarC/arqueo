plugins {
    id("arqueo.java-conventions")
}

// Project names repeat (api, plugin): a group per feature keeps the module coordinates unique.
group = "io.github.gerarc.arqueo.features.classification"
base.archivesName = "features-classification-plugin"

dependencies {
    api(project(":features:classification:api"))
    implementation(project(":features:account:api"))
    implementation(project(":features:data:api"))
    implementation(project(":features:statement:api"))
    implementation(project(":kernel:api"))
    implementation(project(":features:shared:api"))
}
