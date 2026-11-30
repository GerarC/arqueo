// Root project: aggregates the modules. Build logic lives in build-logic/ (convention plugins).

plugins {
    jacoco
}

// Modules left out of the coverage numbers: the UI kit (generic JavaFX components) and the fixtures tool (a
// development aid that is never shipped). Their tests still run.
val coverageIgnored = setOf(":libs:ui-kit", ":tools:fixtures")

// One report for the whole project: gradlew coverageReport -> build/reports/coverage/index.html (and coverage.xml)
val coverageReport = tasks.register<JacocoReport>("coverageReport") {
    group = "verification"
    description = "Aggregated JaCoCo report of every module that is not ignored."
    reports {
        html.required = true
        xml.required = true
        html.outputLocation = layout.buildDirectory.dir("reports/coverage")
        xml.outputLocation = layout.buildDirectory.file("reports/coverage/coverage.xml")
    }
}

gradle.projectsEvaluated {
    coverageReport.configure {
        subprojects.filter { it.path !in coverageIgnored }.forEach { module ->
            module.tasks.withType<JacocoReport>().matching { it.name == "jacocoTestReport" }.forEach { report ->
                dependsOn(report)
                executionData.from(report.executionData.filter { it.exists() })
                classDirectories.from(report.classDirectories)
                sourceDirectories.from(report.sourceDirectories)
            }
        }
    }
}
