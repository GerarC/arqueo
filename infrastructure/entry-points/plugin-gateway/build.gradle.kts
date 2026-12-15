plugins {
    id("arqueo.java-conventions")
}

// What plugins call: the read ports of the plugin contract, served from the application's own ports. Plugins drive
// the application like the UI does, so this is an entry point; it never touches storage.
dependencies {
    implementation(project(":domain"))
    implementation(project(":libs:plugin-api"))
    testImplementation(libs.archunit)
}
