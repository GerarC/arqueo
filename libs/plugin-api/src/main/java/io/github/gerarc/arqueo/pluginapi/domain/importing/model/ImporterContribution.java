package io.github.gerarc.arqueo.pluginapi.domain.importing.model;

import io.github.gerarc.arqueo.pluginapi.domain.importing.spi.FileImporter;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;

import java.util.Objects;

import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.KIND_IMPORTER;

/**
 * Adds a file format Arqueo can import statements from.
 *
 * @param id        identifier, unique among importers
 * @param label     what the format is called, for example {@code Bank CSV}
 * @param extension the file extension without the dot, lowercase letters and digits; {@code pdf} belongs to Arqueo
 * @param importer  reads the file
 */
public record ImporterContribution(String id, String label, String extension, FileImporter importer)
        implements Contribution {

    public ImporterContribution {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(extension, "extension");
        Objects.requireNonNull(importer, "importer");
        if (!extension.matches("[a-z0-9]{1,10}") || extension.equals("pdf")) {
            throw new IllegalArgumentException("extension: lowercase letters and digits, up to 10, not pdf");
        }
    }

    @Override
    public String kind() {
        return KIND_IMPORTER;
    }
}
