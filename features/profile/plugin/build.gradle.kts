plugins {
    id("arqueo.java-conventions")
}

// Project names repeat (api, plugin): a group per feature keeps the module coordinates unique.
group = "io.github.gerarc.arqueo.features.profile"
base.archivesName = "features-profile-plugin"

dependencies {
    api(project(":features:profile:api"))
    implementation(project(":features:analytics:api"))
    implementation(project(":features:statement:api"))
    implementation(project(":features:shared:api"))
}
