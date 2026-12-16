plugins {
    id("arqueo.java-conventions")
}

// Where the program keeps its data and the private database a plugin can ask for (ADR 0031).

// Project names repeat (api, plugin): a group per feature keeps the module coordinates unique.
group = "io.github.gerarc.arqueo.features.storage"
base.archivesName = "features-storage-api"
