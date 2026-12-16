plugins {
    id("arqueo.java-conventions")
}

dependencies {
    implementation(project(":features:extraction:api"))
    implementation(project(":features:importing:api"))
    implementation(project(":features:shared:api"))
    implementation(libs.pdfbox)
}
