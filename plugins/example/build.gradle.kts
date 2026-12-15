plugins {
    id("arqueo.javafx-conventions")
}

// An example plugin: it shows every kind of contribution with invented data (a parser for a made-up format, a theme with
// its own CSS, an action with a shortcut and a view). It is built like any third-party plugin: against the plugin
// contract, never bundling it. Nothing in the application depends on this module.
//   ./gradlew :plugins:example:jar   ->   plugins/example/build/libs/arqueo-example-plugin.jar
dependencies {
    compileOnly(project(":libs:plugin-api-ui"))
    testImplementation(project(":libs:plugin-api-ui"))
}

tasks.jar {
    archiveFileName = "arqueo-example-plugin.jar"
    manifest {
        attributes(
            "Arqueo-Plugin-Api" to "3",
            "Arqueo-Plugin-Class" to "io.github.gerarc.arqueo.example.ExamplePlugin",
            "Arqueo-Plugin-Name" to "Arqueo example plugin",
            "Arqueo-Plugin-Version" to project.version.toString().ifBlank { "0.1" },
            "Arqueo-Plugin-Permissions" to "READ_ACCOUNTS",
        )
    }
}

// The folder a user drops into the plugins folder: plugin.json (the manifest) next to the JAR.
//   ./gradlew :plugins:example:pluginFolder   ->   plugins/example/build/plugin/arqueo-example/
tasks.register<Sync>("pluginFolder") {
    dependsOn(tasks.jar)
    from(tasks.jar)
    into(layout.buildDirectory.dir("plugin/arqueo-example"))
    val version = project.version.toString().ifBlank { "0.1" }
    doLast {
        destinationDir.resolve("plugin.json").writeText(
            "{\"id\":\"arqueo-example\",\"name\":\"Arqueo example plugin\",\"version\":\"$version\",\"api\":\"3\"," +
                "\"class\":\"io.github.gerarc.arqueo.example.ExamplePlugin\",\"permissions\":[\"READ_ACCOUNTS\"],\"scopes\":[]}")
    }
}

// Left out of the coverage numbers (see the root build): no agent and no report for this module.
tasks.withType<JacocoReport>().configureEach { enabled = false }
tasks.withType<Test>().configureEach { extensions.configure<JacocoTaskExtension> { isEnabled = false } }
