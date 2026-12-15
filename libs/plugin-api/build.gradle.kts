plugins {
    id("arqueo.java-conventions")
}

// The contract a plugin is written against. It depends only on the domain module and carries no JavaFX or
// database type, so it stays valid for every frontend.
dependencies {
    api(project(":domain"))
}
