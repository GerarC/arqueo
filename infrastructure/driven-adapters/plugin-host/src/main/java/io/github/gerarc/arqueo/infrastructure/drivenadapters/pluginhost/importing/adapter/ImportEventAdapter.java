package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.importing.adapter;

import io.github.gerarc.arqueo.domain.importing.model.ImportReport;
import io.github.gerarc.arqueo.domain.importing.spi.ImportEventPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.importing.mapper.ImportFinishedMapper;
import io.github.gerarc.arqueo.pluginapi.domain.importing.model.ImportFinished;
import io.github.gerarc.arqueo.pluginapi.domain.importing.spi.ImportListener;

import java.util.List;

/**
 * Tells the import listeners of the running plugins that an import ended. The listeners are replaced as a whole when
 * plugins start or stop. One listener that fails is logged and the others are still told.
 */
public final class ImportEventAdapter implements ImportEventPort {

    private final System.Logger log = System.getLogger(ImportEventAdapter.class.getName());

    private volatile List<ImportListener> listeners = List.of();

    /** The listeners of the running plugins, in plugin file order. */
    public void listen(List<ImportListener> listeners) {
        this.listeners = List.copyOf(listeners);
    }

    @Override
    public void importFinished(ImportReport report) {
        ImportFinished event = ImportFinishedMapper.toEvent(report);
        for (ImportListener listener : listeners) {
            try {
                listener.importFinished(event);
            } catch (Exception | LinkageError e) {
                log.log(System.Logger.Level.WARNING, "A plugin import listener failed", e);
            }
        }
    }
}
