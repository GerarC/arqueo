plugins {
    id("arqueo.javafx-conventions")
}

// Built like any third-party plugin: against the plugin contract, never bundling it. Nothing in the application
// depends on this module.   ./gradlew :plugins:year-gaps:jar   ->   plugins/year-gaps/build/libs/arqueo-year-gaps.jar
dependencies {
    compileOnly(project(":libs:plugin-api-ui"))
}

tasks.jar {
    archiveFileName = "arqueo-year-gaps.jar"
    manifest {
        attributes(
            "Arqueo-Plugin-Api" to "3",
            "Arqueo-Plugin-Class" to "io.github.gerarc.arqueo.plugins.yeargaps.YearGapsPlugin",
            "Arqueo-Plugin-Name" to "Year gaps view",
            "Arqueo-Plugin-Version" to "0.1",
            "Arqueo-Plugin-Permissions" to "READ_ACCOUNTS",
        )
    }
}

// The folder a user drops into the plugins folder: plugin.json (the manifest) next to the JAR.
//   ./gradlew :plugins:year-gaps:pluginFolder   ->   plugins/year-gaps/build/plugin/arqueo-year-gaps/
tasks.register<Sync>("pluginFolder") {
    dependsOn(tasks.jar)
    from(tasks.jar)
    into(layout.buildDirectory.dir("plugin/arqueo-year-gaps"))
    val version = "0.1"
    doLast {
        destinationDir.resolve("plugin.json").writeText(
            "{\"id\":\"arqueo-year-gaps\",\"name\":\"Year gaps view\",\"version\":\"$version\",\"api\":\"3\"," +
                "\"class\":\"io.github.gerarc.arqueo.plugins.yeargaps.YearGapsPlugin\",\"permissions\":[\"READ_ACCOUNTS\"],\"scopes\":[]}")
    }
}

// Left out of the coverage numbers (see the root build): no agent and no report for this module.
tasks.withType<JacocoReport>().configureEach { enabled = false }
tasks.withType<Test>().configureEach { extensions.configure<JacocoTaskExtension> { isEnabled = false } }
