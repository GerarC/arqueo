plugins {
    id("arqueo.java-conventions")
}

dependencies {
    implementation(project(":features:shared:api"))
    implementation(project(":features:tax:api"))
}
