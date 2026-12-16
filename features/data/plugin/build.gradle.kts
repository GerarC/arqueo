plugins {
    id("arqueo.java-conventions")
}

// Project names repeat (api, plugin): a group per feature keeps the module coordinates unique.
group = "io.github.gerarc.arqueo.features.data"
base.archivesName = "features-data-plugin"

dependencies {
    api(project(":features:data:api"))
    implementation(project(":libs:kernel-api"))
    implementation(project(":shared-kernel"))
    testImplementation(project(":features:classification:api"))
    testImplementation(project(":features:classification:plugin"))
}
