plugins {
    id("arqueo.java-conventions")
}

// Project names repeat (api, plugin): a group per feature keeps the module coordinates unique.
group = "io.github.gerarc.arqueo.features.audit"
base.archivesName = "features-audit-api"

dependencies {
    api(project(":features:account:api"))
    api(project(":features:importing:api"))
    api(project(":features:statement:api"))
    api(project(":features:shared:api"))
}
