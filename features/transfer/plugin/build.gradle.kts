plugins {
    id("arqueo.java-conventions")
}

// Project names repeat (api, plugin): a group per feature keeps the module coordinates unique.
group = "io.github.gerarc.arqueo.features.transfer"
base.archivesName = "features-transfer-plugin"

dependencies {
    api(project(":features:transfer:api"))
    implementation(project(":features:data:api"))
    implementation(project(":libs:kernel-api"))
    implementation(project(":shared-kernel"))
    testImplementation(project(":features:movement:api"))
}
