package io.github.gerarc.arqueo.domain.importing.spi;

import java.util.List;

/** The importers of files that are not PDF statements, those contributed by the running user plugins. */
public interface StatementImporterSource {

    List<StatementImporter> importers();
}
