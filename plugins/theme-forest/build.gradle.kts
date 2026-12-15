plugins {
    id("arqueo.javafx-conventions")
}

// Built like any third-party plugin: against the plugin contract, never bundling it. Nothing in the application
// depends on this module.   ./gradlew :plugins:theme-forest:jar   ->   plugins/theme-forest/build/libs/arqueo-theme-forest.jar
dependencies {
    compileOnly(project(":libs:plugin-api-ui"))
}

tasks.jar {
    archiveFileName = "arqueo-theme-forest.jar"
    manifest {
        attributes(
            "Arqueo-Plugin-Api" to "3",
            "Arqueo-Plugin-Class" to "io.github.gerarc.arqueo.plugins.forest.ForestPlugin",
            "Arqueo-Plugin-Name" to "Forest theme",
            "Arqueo-Plugin-Version" to "0.1",
            "Arqueo-Plugin-Permissions" to "",
        )
    }
}

// Left out of the coverage numbers (see the root build): no agent and no report for this module.
tasks.withType<JacocoReport>().configureEach { enabled = false }
tasks.withType<Test>().configureEach { extensions.configure<JacocoTaskExtension> { isEnabled = false } }
