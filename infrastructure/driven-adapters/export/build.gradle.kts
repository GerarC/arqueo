plugins {
    id("arqueo.java-conventions")
}

dependencies {
    implementation(project(":features:export:api"))
    implementation(project(":kernel:api"))
    implementation(libs.poi.ooxml)
}
