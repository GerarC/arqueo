plugins {
    id("arqueo.java-conventions")
}

dependencies {
    // Extension-point constants of a feature's API are typed with the kernel's ExtensionPoint (ADR 0031).
    api(project(":libs:kernel-api"))
    testImplementation(libs.archunit)
}
