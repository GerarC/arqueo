plugins {
    id("arqueo.javafx-conventions")
}

// Texts, formats, mappers, preferences and the contract between the window and the view plugins.
group = "io.github.gerarc.arqueo.entrypoints"
base.archivesName = "ui-core"

dependencies {
    api(project(":features:account:api"))
    api(project(":features:data:api"))
    api(project(":features:keybinding:api"))
    api(project(":features:plugin:api"))
    api(project(":libs:plugin-api-ui"))
    api(project(":features:analytics:api"))
    api(project(":features:classification:api"))
    api(project(":features:coverage:api"))
    api(project(":features:export:api"))
    api(project(":features:extraction:api"))
    api(project(":features:importing:api"))
    api(project(":features:movement:api"))
    api(project(":features:shared:api"))
    api(project(":features:statement:api"))
    api(project(":libs:plugin-api"))
    api(project(":libs:ui-kit"))
    testImplementation(libs.archunit)
}
