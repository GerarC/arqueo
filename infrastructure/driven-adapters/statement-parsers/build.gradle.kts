plugins {
    id("arqueo.java-conventions")
}

dependencies {
    implementation(project(":domain"))
    testImplementation(project(":tools:fixtures"))
    testImplementation(libs.archunit)
}
