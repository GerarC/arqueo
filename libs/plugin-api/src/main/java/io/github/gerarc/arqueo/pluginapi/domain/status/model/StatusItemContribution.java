package io.github.gerarc.arqueo.pluginapi.domain.status.model;

import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;

import java.util.Objects;
import java.util.Optional;

import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.KIND_STATUS;

/**
 * A short item in the status area of the window: a label and, when a query is given, the first row's {@code valueField}
 * after it (the query runs with the plugin's own data scopes). Keep the label short.
 *
 * @param id         unique among status items
 * @param label      the text
 * @param tone       how it looks
 * @param query      what to ask for the value, or empty to show the label alone
 * @param valueField the field or aggregate alias to show; ignored without a query
 */
public record StatusItemContribution(String id, String label, StatusTone tone, Optional<DataQuery> query,
        String valueField) implements Contribution {

    public StatusItemContribution {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(tone, "tone");
        Objects.requireNonNull(query, "query");
        Objects.requireNonNull(valueField, "valueField");
    }

    /** A label alone. */
    public static StatusItemContribution of(String id, String label, StatusTone tone) {
        return new StatusItemContribution(id, label, tone, Optional.empty(), "");
    }

    @Override
    public String kind() {
        return KIND_STATUS;
    }
}
