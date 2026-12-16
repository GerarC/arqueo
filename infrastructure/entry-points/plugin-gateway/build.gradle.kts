plugins {
    id("arqueo.java-conventions")
}

// What plugins call: the read ports of the plugin contract, served from the application's own ports. Plugins drive
// the application like the UI does, so this is an entry point; it never touches storage.
dependencies {
    implementation(project(":features:analytics:api"))
    implementation(project(":features:coverage:api"))
    implementation(project(":features:data:api"))
    implementation(project(":features:movement:api"))
    implementation(project(":features:shared:api"))
    implementation(project(":libs:plugin-api"))
    testImplementation(libs.archunit)
}
