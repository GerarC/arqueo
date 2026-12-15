package io.github.gerarc.arqueo.pluginapi.domain.importing.spi;

import io.github.gerarc.arqueo.pluginapi.domain.importing.model.ImportFinished;

/**
 * Told when an import of statements ends. It is called on the thread that imported, after the data is stored, and
 * never on the JavaFX thread: return quickly, and move any slow work to your own thread. A listener that throws is
 * logged and does not affect the import or the other listeners.
 */
public interface ImportListener {

    void importFinished(ImportFinished event);
}
