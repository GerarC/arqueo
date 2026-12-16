plugins {
    id("arqueo.java-conventions")
}

// Project names repeat (api, plugin): a group per feature keeps the module coordinates unique.
group = "io.github.gerarc.arqueo.features.account"
base.archivesName = "features-account-plugin"

dependencies {
    api(project(":features:account:api"))
    implementation(project(":features:data:api"))
    implementation(project(":kernel:api"))
    implementation(project(":features:shared:api"))
}
