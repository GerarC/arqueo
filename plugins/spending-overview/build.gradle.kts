plugins {
    id("arqueo.java-conventions")
}

// A headless plugin: it ships no UI code, only widget specs the application draws. Built like any third-party plugin,
// against the plugin contract only.   ./gradlew :plugins:spending-overview:pluginFolder   ->   plugins/spending-overview/build/plugin/
dependencies {
    compileOnly(project(":libs:plugin-api"))
}

tasks.jar {
    archiveFileName = "arqueo-spending-overview.jar"
}

tasks.register<Sync>("pluginFolder") {
    dependsOn(tasks.jar)
    from(tasks.jar)
    into(layout.buildDirectory.dir("plugin/arqueo-spending-overview"))
    doLast {
        destinationDir.resolve("plugin.json").writeText(
            "{\"id\":\"arqueo-spending-overview\",\"name\":\"Spending overview\",\"version\":\"0.1\"," +
                "\"api\":\"3\",\"class\":\"io.github.gerarc.arqueo.plugins.spendingoverview.SpendingOverviewPlugin\"," +
                "\"permissions\":[],\"scopes\":[\"data:movement:read\",\"data:summary:read\",\"data:budget:read\"],\"isolation\":\"process\"}")
    }
}

// Left out of the coverage numbers (see the root build): no agent and no report for this module.
tasks.withType<JacocoReport>().configureEach { enabled = false }
tasks.withType<Test>().configureEach { extensions.configure<JacocoTaskExtension> { isEnabled = false } }
