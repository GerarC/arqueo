plugins {
    id("arqueo.java-conventions")
}

dependencies {
    implementation(project(":features:tax:api"))
    implementation(project(":libs:kernel-api"))
    implementation(project(":shared-kernel"))
}
