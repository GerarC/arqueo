plugins {
    id("arqueo.java-conventions")
}

// The microkernel: loads, orders, connects and stops plugins. It knows nothing about statements, money, SQL or JavaFX;
// only the plugin contracts of the shared API. Every feature of Arqueo is a plugin on top of it (ADR 0031).
// Project names repeat (api, plugin): a group per module family keeps the module coordinates unique.
group = "io.github.gerarc.arqueo.features.shared"
base.archivesName = "features-shared-plugin"

dependencies {
    api(project(":features:shared:api"))
    testImplementation(libs.archunit)
}
