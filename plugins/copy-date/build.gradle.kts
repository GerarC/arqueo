plugins {
    id("arqueo.javafx-conventions")
}

// Built like any third-party plugin: against the plugin contract, never bundling it. Nothing in the application
// depends on this module.   ./gradlew :plugins:copy-date:jar   ->   plugins/copy-date/build/libs/arqueo-copy-date.jar
dependencies {
    compileOnly(project(":libs:plugin-api-ui"))
}

tasks.jar {
    archiveFileName = "arqueo-copy-date.jar"
    manifest {
        attributes(
            "Arqueo-Plugin-Api" to "3",
            "Arqueo-Plugin-Class" to "io.github.gerarc.arqueo.plugins.copydate.CopyDatePlugin",
            "Arqueo-Plugin-Name" to "Copy today's date",
            "Arqueo-Plugin-Version" to "0.1",
            "Arqueo-Plugin-Permissions" to "",
        )
    }
}

// The folder a user drops into the plugins folder: plugin.json (the manifest) next to the JAR.
//   ./gradlew :plugins:copy-date:pluginFolder   ->   plugins/copy-date/build/plugin/arqueo-copy-date/
tasks.register<Sync>("pluginFolder") {
    dependsOn(tasks.jar)
    from(tasks.jar)
    into(layout.buildDirectory.dir("plugin/arqueo-copy-date"))
    val version = "0.1"
    doLast {
        destinationDir.resolve("plugin.json").writeText(
            "{\"id\":\"arqueo-copy-date\",\"name\":\"Copy today's date\",\"version\":\"$version\",\"api\":\"3\"," +
                "\"class\":\"io.github.gerarc.arqueo.plugins.copydate.CopyDatePlugin\",\"permissions\":[],\"scopes\":[]}")
    }
}

// Left out of the coverage numbers (see the root build): no agent and no report for this module.
tasks.withType<JacocoReport>().configureEach { enabled = false }
tasks.withType<Test>().configureEach { extensions.configure<JacocoTaskExtension> { isEnabled = false } }
