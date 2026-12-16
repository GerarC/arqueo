plugins {
    id("arqueo.java-conventions")
}

// Project names repeat (api, plugin): a group per feature keeps the module coordinates unique.
group = "io.github.gerarc.arqueo.features.planning"
base.archivesName = "features-planning-plugin"

dependencies {
    api(project(":features:planning:api"))
    implementation(project(":features:analytics:api"))
    implementation(project(":features:classification:api"))
    implementation(project(":features:coverage:api"))
    implementation(project(":features:data:api"))
    implementation(project(":features:importing:api"))
    implementation(project(":features:profile:api"))
    implementation(project(":kernel:api"))
    implementation(project(":features:shared:api"))
    testImplementation(project(":features:statement:api"))
}
