plugins {
    id("arqueo.java-conventions")
}

dependencies {
    implementation(project(":features:storage:api"))
    implementation(project(":features:tax:api"))
    implementation(project(":kernel:api"))
    implementation(project(":features:shared:api"))
}
