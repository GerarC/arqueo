package io.github.gerarc.arqueo.domain.importing.model;

/** What happened to one file during an import run. Never carries the file name or path. */
public sealed interface FileImportResult permits Imported, AlreadyImported, ReadAgain, Failed, Unsupported {
}
