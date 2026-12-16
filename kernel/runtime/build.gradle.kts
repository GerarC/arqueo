plugins {
    id("arqueo.java-conventions")
}

// The microkernel: loads, orders, connects and stops plugins. It knows nothing about statements, money, SQL or JavaFX;
// only the kernel API. Every feature of Arqueo is a plugin on top of it (ADR 0031).
// Project names repeat (api): a group per module family keeps the module coordinates unique.
group = "io.github.gerarc.arqueo.kernel"
base.archivesName = "kernel-runtime"

dependencies {
    api(project(":kernel:api"))
    testImplementation(libs.archunit)
}
