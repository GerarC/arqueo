package io.github.gerarc.arqueo.domain.data.utils.constants;

import io.github.gerarc.arqueo.domain.data.spi.EntitySource;
import io.github.gerarc.arqueo.domain.data.spi.EntityWriter;
import io.github.gerarc.arqueo.kernelapi.extension.model.ExtensionPoint;

/** The extension points the data plugin owns: every feature adds the entities it owns to the data catalog. */
public final class DataExtensionPoints {

    private DataExtensionPoints() {
    }

    /** A readable entity of the catalog (movements, accounts, budgets...). */
    public static final ExtensionPoint<EntitySource> ENTITY_SOURCE =
            new ExtensionPoint<>("data.entity-source", EntitySource.class);

    /** The way one writable entity is changed; every change goes through its use cases and the audit log. */
    public static final ExtensionPoint<EntityWriter> ENTITY_WRITER =
            new ExtensionPoint<>("data.entity-writer", EntityWriter.class);
}
