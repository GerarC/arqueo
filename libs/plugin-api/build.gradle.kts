plugins {
    id("arqueo.java-conventions")
}

// The contract a plugin is written against, and the only thing a plugin needs to compile. It depends on nothing: not
// on the domain, not on JavaFX, not on a database. The application maps it to its own model at its edge (plugin-host
// adapts what plugins implement, plugin-gateway serves what they read), so the domain can change without breaking
// plugins and the contract can be published on its own.

dependencies {
    testImplementation(libs.archunit)
}
