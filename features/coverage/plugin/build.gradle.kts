plugins {
    id("arqueo.java-conventions")
}

// Project names repeat (api, plugin): a group per feature keeps the module coordinates unique.
group = "io.github.gerarc.arqueo.features.coverage"
base.archivesName = "features-coverage-plugin"

dependencies {
    api(project(":features:coverage:api"))
    implementation(project(":features:account:api"))
    implementation(project(":features:data:api"))
    implementation(project(":features:importing:api"))
    implementation(project(":features:statement:api"))
    implementation(project(":kernel:api"))
    implementation(project(":features:shared:api"))
}
