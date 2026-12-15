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

// The folder a user drops into the plugins folder: plugin.json (the manifest) next to the JAR.
//   ./gradlew :plugins:theme-forest:pluginFolder   ->   plugins/theme-forest/build/plugin/arqueo-theme-forest/
tasks.register<Sync>("pluginFolder") {
    dependsOn(tasks.jar)
    from(tasks.jar)
    into(layout.buildDirectory.dir("plugin/arqueo-theme-forest"))
    val version = "0.1"
    doLast {
        destinationDir.resolve("plugin.json").writeText(
            "{\"id\":\"arqueo-theme-forest\",\"name\":\"Forest theme\",\"version\":\"$version\",\"api\":\"3\"," +
                "\"class\":\"io.github.gerarc.arqueo.plugins.forest.ForestPlugin\",\"permissions\":[],\"scopes\":[]}")
    }
}

// Left out of the coverage numbers (see the root build): no agent and no report for this module.
tasks.withType<JacocoReport>().configureEach { enabled = false }
tasks.withType<Test>().configureEach { extensions.configure<JacocoTaskExtension> { isEnabled = false } }
