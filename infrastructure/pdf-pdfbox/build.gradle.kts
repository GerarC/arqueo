plugins {
    id("arqueo.java-conventions")
}

dependencies {
    implementation(project(":domain"))
    implementation(libs.pdfbox)
}
