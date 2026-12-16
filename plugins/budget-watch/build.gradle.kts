plugins {
    id("arqueo.java-conventions")
}

// A headless plugin that uses events, a settings section and a status item: it tells the user when a budget is exceeded.
// Built like any third-party plugin, against the plugin contract only; nothing in the application depends on it.
//   ./gradlew :plugins:budget-watch:pluginFolder   ->   plugins/budget-watch/build/plugin/arqueo-budget-watch/
dependencies {
    compileOnly(project(":libs:plugin-api"))
    testImplementation(project(":libs:plugin-api"))
    testImplementation(project(":libs:plugin-testkit"))
}

tasks.jar {
    archiveFileName = "arqueo-budget-watch.jar"
}

tasks.register<Sync>("pluginFolder") {
    dependsOn(tasks.jar)
    from(tasks.jar)
    into(layout.buildDirectory.dir("plugin/arqueo-budget-watch"))
    doLast {
        destinationDir.resolve("plugin.json").writeText(
            "{\"id\":\"arqueo-budget-watch\",\"name\":\"Budget watch\",\"version\":\"0.1\"," +
                "\"api\":\"3\",\"class\":\"io.github.gerarc.arqueo.plugins.budgetwatch.BudgetWatchPlugin\"," +
                "\"permissions\":[\"READ_REPORTS\"],\"scopes\":[\"data:budget:read\"]}")
    }
}

// Left out of the coverage numbers (see the root build): no agent and no report for this module.
tasks.withType<JacocoReport>().configureEach { enabled = false }
tasks.withType<Test>().configureEach { extensions.configure<JacocoTaskExtension> { isEnabled = false } }
