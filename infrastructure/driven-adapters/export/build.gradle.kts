plugins {
    id("arqueo.java-conventions")
}

dependencies {
    implementation(project(":domain"))
    implementation(project(":libs:kernel-api"))
    implementation(libs.poi.ooxml)
}
