plugins {
    id("arqueo.java-conventions")
}

// Project names repeat (api, plugin): a group per feature keeps the module coordinates unique.
group = "io.github.gerarc.arqueo.features.audit"
base.archivesName = "features-audit-plugin"

dependencies {
    api(project(":features:audit:api"))
    implementation(project(":features:account:api"))
    implementation(project(":features:movement:api"))
    implementation(project(":features:statement:api"))
    implementation(project(":kernel:api"))
    implementation(project(":features:shared:api"))
    testImplementation(project(":features:importing:api"))
}
