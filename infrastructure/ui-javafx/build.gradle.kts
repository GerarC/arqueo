plugins {
    id("arqueo.java-conventions")
}

// Entry adapter + composition root: the only module that wires adapters together.
dependencies {
    implementation(project(":domain"))
    implementation(project(":application"))
}
