plugins {
    id("arqueo.java-conventions")
}

// Project names repeat (api, plugin): a group per feature keeps the module coordinates unique.
group = "io.github.gerarc.arqueo.features.importing"
base.archivesName = "features-importing-plugin"

dependencies {
    api(project(":features:importing:api"))
    implementation(project(":features:classification:api"))
    implementation(project(":features:extraction:api"))
    implementation(project(":features:statement:api"))
    implementation(project(":features:transfer:api"))
    implementation(project(":features:shared:api"))
    testImplementation(project(":features:account:api"))
    testImplementation(project(":features:extraction:plugin"))
    testImplementation(project(":features:statement:plugin"))
}
