plugins {
    id("arqueo.java-conventions")
}

// Project names repeat (api, plugin): a group per feature keeps the module coordinates unique.
group = "io.github.gerarc.arqueo.features.statement"
base.archivesName = "features-statement-plugin"

dependencies {
    api(project(":features:statement:api"))
    implementation(project(":features:shared:api"))
}
