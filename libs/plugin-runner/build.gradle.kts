plugins {
    id("arqueo.java-conventions")
}

// The process an isolated plugin runs in, and the wire format between it and Arqueo (one JSON message per line over
// stdin/stdout). It depends only on the plugin contract, so the child JVM never sees the domain, the database or any
// adapter: the process is the boundary.
dependencies {
    api(project(":libs:plugin-api"))
}
