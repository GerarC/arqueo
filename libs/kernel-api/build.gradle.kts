plugins {
    id("arqueo.java-conventions")
}

// What every plugin, bundled or third-party, is compiled against: descriptor, context, extension points and services.
// It depends on nothing (not on the domain, not on JavaFX, not on a database): the kernel knows plugins, not Arqueo.
dependencies {
    testImplementation(libs.archunit)
}
