plugins {
    id("arqueo.java-conventions")
}

dependencies {
    implementation(project(":features:storage:api"))
    implementation(project(":features:account:api"))
    implementation(project(":features:analytics:api"))
    implementation(project(":features:audit:api"))
    implementation(project(":features:certificate:api"))
    implementation(project(":features:classification:api"))
    implementation(project(":features:data:api"))
    implementation(project(":features:importing:api"))
    implementation(project(":features:keybinding:api"))
    implementation(project(":features:movement:api"))
    implementation(project(":features:planning:api"))
    implementation(project(":features:statement:api"))
    implementation(project(":features:taxentry:api"))
    implementation(project(":features:transfer:api"))
    implementation(project(":kernel:api"))
    implementation(project(":features:shared:api"))
    implementation(libs.sqlite.jdbc)
    implementation(libs.jdbi.core)
    testImplementation(libs.archunit)
}

// sqlite-jdbc loads a native library; Java 25 warns unless native access is enabled explicitly.
tasks.withType<Test>().configureEach {
    jvmArgs("--enable-native-access=ALL-UNNAMED")
}
