package io.github.gerarc.arqueo.domain.importing.spi;

import io.github.gerarc.arqueo.domain.importing.model.ImportReport;

/** Tells whoever listens (the plugins) that an import ended, after its data is stored. */
public interface ImportEventPort {

    void importFinished(ImportReport report);

    /** Nobody listens. */
    static ImportEventPort none() {
        return report -> { };
    }
}
