package io.github.gerarc.arqueo.pluginapi.domain.importing.model;

/**
 * An import of statements ended. Only counts: no file name, path or content of a statement reaches a plugin through
 * this event.
 *
 * @param imported        files read and stored
 * @param alreadyImported files that were stored before (the same bytes)
 * @param failed          files that could not be read, parsed or reconciled
 * @param unsupported     files no parser recognized
 */
public record ImportFinished(int imported, int alreadyImported, int failed, int unsupported) {

    public ImportFinished {
        if (imported < 0 || alreadyImported < 0 || failed < 0 || unsupported < 0) {
            throw new IllegalArgumentException("Counts cannot be negative");
        }
    }
}
