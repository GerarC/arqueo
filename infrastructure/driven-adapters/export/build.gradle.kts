plugins {
    id("arqueo.java-conventions")
}

dependencies {
    implementation(project(":features:export:api"))
    implementation(project(":libs:kernel-api"))
    implementation(libs.poi.ooxml)
}
