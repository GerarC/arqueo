plugins {
    id("arqueo.java-conventions")
}

// A headless plugin that WRITES: after an import it gives a category to the movements whose description has a keyword.
// Built like any third-party plugin, against the plugin contract only; nothing in the application depends on it.
//   ./gradlew :plugins:keyword-classifier:pluginFolder   ->   plugins/keyword-classifier/build/plugin/arqueo-keyword-classifier/
dependencies {
    compileOnly(project(":libs:plugin-api"))
    testImplementation(project(":libs:plugin-api"))
    testImplementation(project(":libs:plugin-testkit"))
}

tasks.jar {
    archiveFileName = "arqueo-keyword-classifier.jar"
}

tasks.register<Sync>("pluginFolder") {
    dependsOn(tasks.jar)
    from(tasks.jar)
    into(layout.buildDirectory.dir("plugin/arqueo-keyword-classifier"))
    doLast {
        destinationDir.resolve("plugin.json").writeText(
            "{\"id\":\"arqueo-keyword-classifier\",\"name\":\"Keyword classifier\",\"version\":\"0.1\"," +
                "\"api\":\"3\",\"class\":\"io.github.gerarc.arqueo.plugins.keywordclassifier.KeywordClassifierPlugin\"," +
                "\"permissions\":[\"READ_IMPORTS\"],\"scopes\":[\"data:movement:read\",\"data:movement.description:read\",\"data:movement:write\",\"data:category:read\"]}")
    }
}

// Left out of the coverage numbers (see the root build): no agent and no report for this module.
tasks.withType<JacocoReport>().configureEach { enabled = false }
tasks.withType<Test>().configureEach { extensions.configure<JacocoTaskExtension> { isEnabled = false } }
