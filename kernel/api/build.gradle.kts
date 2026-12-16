plugins {
    id("arqueo.java-conventions")
}

// What every plugin, bundled or third-party, is compiled against: descriptor, context, extension points and services.
// It depends on nothing (not on the domain, not on JavaFX, not on a database): the kernel knows plugins, not Arqueo.
// Project names repeat (api): a group per module family keeps the module coordinates unique.
group = "io.github.gerarc.arqueo.kernel"
base.archivesName = "kernel-api"

dependencies {
    testImplementation(libs.archunit)
}
