plugins {
    id("arqueo.java-conventions")
}

// Two file formats and no UI: a Markdown table exporter and a CSV statement importer.
//   ./gradlew :plugins:file-formats:pluginFolder   ->   plugins/file-formats/build/plugin/arqueo-file-formats/
dependencies {
    compileOnly(project(":libs:plugin-api"))
}

tasks.jar {
    archiveFileName = "arqueo-file-formats.jar"
}

tasks.register<Sync>("pluginFolder") {
    dependsOn(tasks.jar)
    from(tasks.jar)
    into(layout.buildDirectory.dir("plugin/arqueo-file-formats"))
    doLast {
        destinationDir.resolve("plugin.json").writeText(
            "{\"id\":\"arqueo-file-formats\",\"name\":\"File formats\",\"version\":\"0.1\",\"api\":\"3\"," +
                "\"class\":\"io.github.gerarc.arqueo.plugins.fileformats.FileFormatsPlugin\"," +
                "\"permissions\":[],\"scopes\":[]}")
    }
}

tasks.withType<JacocoReport>().configureEach { enabled = false }
tasks.withType<Test>().configureEach { extensions.configure<JacocoTaskExtension> { isEnabled = false } }
