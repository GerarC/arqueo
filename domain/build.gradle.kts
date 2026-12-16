plugins {
    id("arqueo.java-conventions")
}

// Aggregator: the API modules of every feature (features/<feature>/api) and the shared kernel, so existing
// consumers keep depending on ":domain". The code lives in the feature modules (ADR 0031).
dependencies {
    api(project(":shared-kernel"))
    api(project(":features:account:api"))
    api(project(":features:analytics:api"))
    api(project(":features:audit:api"))
    api(project(":features:certificate:api"))
    api(project(":features:classification:api"))
    api(project(":features:coverage:api"))
    api(project(":features:data:api"))
    api(project(":features:export:api"))
    api(project(":features:extraction:api"))
    api(project(":features:importing:api"))
    api(project(":features:keybinding:api"))
    api(project(":features:movement:api"))
    api(project(":features:planning:api"))
    api(project(":features:plugin:api"))
    api(project(":features:profile:api"))
    api(project(":features:statement:api"))
    api(project(":features:sync:api"))
    api(project(":features:tax:api"))
    api(project(":features:taxentry:api"))
    api(project(":features:transfer:api"))
    api(project(":libs:kernel-api"))
    testImplementation(libs.archunit)
}
