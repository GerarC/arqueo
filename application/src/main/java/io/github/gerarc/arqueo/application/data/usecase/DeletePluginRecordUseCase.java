package io.github.gerarc.arqueo.application.data.usecase;

import io.github.gerarc.arqueo.domain.data.api.DeletePluginRecordServicePort;
import io.github.gerarc.arqueo.domain.data.spi.PluginRecordCommandPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;

import java.util.Objects;

/** Removes one record of a plugin's own data (a soft delete: the row stays, marked). */
public final class DeletePluginRecordUseCase implements DeletePluginRecordServicePort {

    private final PluginRecordCommandPort commands;
    private final ClockPort clock;

    public DeletePluginRecordUseCase(PluginRecordCommandPort commands, ClockPort clock) {
        this.commands = Objects.requireNonNull(commands, "commands");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public void deletePluginRecord(String pluginId, String collection, String id) {
        commands.delete(pluginId, collection, id, clock.now());
    }
}
