package io.github.gerarc.arqueo.domain.storage.spi;

import io.github.gerarc.arqueo.domain.storage.model.SchemaMigration;

import java.util.List;

/**
 * Gives a plugin a private database of its own. It is optional: a plugin that does not need tables never asks for one.
 * The migrations are applied in order, each once, and a released script that changes makes the call fail.
 */
public interface PluginSchemaPort {

    /** Opens (creating when absent) the private database of a plugin and applies its pending migrations. */
    PluginDatabase open(String pluginId, List<SchemaMigration> migrations, boolean readsApplicationData);

    /** Deletes the private database of a plugin. A copy is kept in the backups folder first. */
    void drop(String pluginId);
}
