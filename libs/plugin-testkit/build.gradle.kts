plugins {
    id("arqueo.java-conventions")
}

// What a plugin author needs to test a plugin without Arqueo: a PluginContext that records what the plugin contributes
// and serves the data API, services and texts from memory. It depends only on the plugin contract.
dependencies {
    api(project(":libs:plugin-api"))
}
