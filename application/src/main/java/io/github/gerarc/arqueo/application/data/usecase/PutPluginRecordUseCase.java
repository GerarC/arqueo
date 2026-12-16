package io.github.gerarc.arqueo.application.data.usecase;

import io.github.gerarc.arqueo.domain.data.api.PutPluginRecordServicePort;
import io.github.gerarc.arqueo.domain.data.exception.DataQueryException;
import io.github.gerarc.arqueo.domain.data.model.PluginRecord;
import io.github.gerarc.arqueo.domain.data.spi.PluginRecordCommandPort;
import io.github.gerarc.arqueo.domain.data.spi.PluginRecordQueryPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;

import java.util.Map;
import java.util.Objects;

import static io.github.gerarc.arqueo.application.data.utils.constants.DataConstants.MAX_PLUGIN_RECORDS;
import static io.github.gerarc.arqueo.application.data.utils.constants.DataConstants.MAX_PLUGIN_VALUE_LENGTH;
import static io.github.gerarc.arqueo.application.data.utils.constants.DataConstants.PLUGIN_NAME_PATTERN;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.BAD_VALUE;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.QUOTA_EXCEEDED;

/** Stores a plugin's own record after checking the names, the size of the values and the plugin's quota. */
public final class PutPluginRecordUseCase implements PutPluginRecordServicePort {

    private final PluginRecordCommandPort commands;
    private final PluginRecordQueryPort queries;
    private final ClockPort clock;

    public PutPluginRecordUseCase(PluginRecordCommandPort commands, PluginRecordQueryPort queries, ClockPort clock) {
        this.commands = Objects.requireNonNull(commands, "commands");
        this.queries = Objects.requireNonNull(queries, "queries");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public void putPluginRecord(PluginRecord record) {
        if (!record.collection().matches(PLUGIN_NAME_PATTERN) || !record.id().matches(PLUGIN_NAME_PATTERN)
                || record.pluginId().isBlank()) {
            throw new DataQueryException(BAD_VALUE, "name");
        }
        for (Map.Entry<String, String> value : record.values().entrySet()) {
            if (!value.getKey().matches(PLUGIN_NAME_PATTERN) || value.getValue().length() > MAX_PLUGIN_VALUE_LENGTH) {
                throw new DataQueryException(BAD_VALUE, value.getKey());
            }
        }
        if (!queries.exists(record.pluginId(), record.collection(), record.id())
                && queries.count(record.pluginId()) >= MAX_PLUGIN_RECORDS) {
            throw new DataQueryException(QUOTA_EXCEEDED, record.collection());
        }
        commands.put(record, clock.now());
    }
}
