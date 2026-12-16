plugins {
    id("arqueo.java-conventions")
}

dependencies {
    implementation(project(":features:export:api"))
    implementation(project(":features:shared:api"))
    implementation(libs.poi.ooxml)
}
