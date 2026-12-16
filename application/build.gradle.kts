plugins {
    id("arqueo.java-conventions")
}

// Aggregator: the implementation of every feature (features/<feature>/plugin), so existing consumers keep
// depending on ":application". The code lives in the feature modules (ADR 0031).
dependencies {
    api(project(":domain"))
    api(project(":features:account:plugin"))
    api(project(":features:analytics:plugin"))
    api(project(":features:audit:plugin"))
    api(project(":features:certificate:plugin"))
    api(project(":features:classification:plugin"))
    api(project(":features:coverage:plugin"))
    api(project(":features:data:plugin"))
    api(project(":features:export:plugin"))
    api(project(":features:importing:plugin"))
    api(project(":features:keybinding:plugin"))
    api(project(":features:movement:plugin"))
    api(project(":features:planning:plugin"))
    api(project(":features:plugin:plugin"))
    api(project(":features:profile:plugin"))
    api(project(":features:statement:plugin"))
    api(project(":features:tax:plugin"))
    api(project(":features:taxentry:plugin"))
    api(project(":features:transfer:plugin"))
    testImplementation(libs.archunit)
}
