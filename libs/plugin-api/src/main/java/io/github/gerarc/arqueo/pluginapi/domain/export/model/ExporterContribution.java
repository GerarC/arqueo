package io.github.gerarc.arqueo.pluginapi.domain.export.model;

import io.github.gerarc.arqueo.pluginapi.domain.export.spi.TableWriter;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;

import java.util.Objects;

import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.KIND_EXPORTER;

/**
 * Adds a file format to the export of tables (the movements on screen today). The user picks it in the save dialog.
 *
 * @param id        identifier, unique among exporters
 * @param label     what the format is called in the dialog, for example {@code Markdown table}
 * @param extension the file extension without the dot, lowercase letters and digits; {@code csv} and {@code xlsx}
 *                  belong to Arqueo
 * @param writer    writes the table
 */
public record ExporterContribution(String id, String label, String extension, TableWriter writer)
        implements Contribution {

    public ExporterContribution {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(extension, "extension");
        Objects.requireNonNull(writer, "writer");
        if (!extension.matches("[a-z0-9]{1,10}")) {
            throw new IllegalArgumentException("extension: lowercase letters and digits, up to 10");
        }
    }

    @Override
    public String kind() {
        return KIND_EXPORTER;
    }
}
