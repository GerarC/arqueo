plugins {
    id("arqueo.java-conventions")
}

dependencies {
    api(project(":domain"))
    testImplementation(libs.archunit)
}
