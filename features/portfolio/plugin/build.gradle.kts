plugins {
    id("arqueo.java-conventions")
}

// Project names repeat (api, plugin): a group per feature keeps the module coordinates unique.
group = "io.github.gerarc.arqueo.features.portfolio"
base.archivesName = "features-portfolio-plugin"

dependencies {
    api(project(":features:portfolio:api"))
    implementation(project(":features:account:api"))
    implementation(project(":features:statement:api"))
    implementation(project(":features:shared:api"))
}
