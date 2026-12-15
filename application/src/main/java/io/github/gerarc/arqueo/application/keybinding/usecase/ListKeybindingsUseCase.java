package io.github.gerarc.arqueo.application.keybinding.usecase;

import io.github.gerarc.arqueo.application.keybinding.utils.KeybindingRegistry;
import io.github.gerarc.arqueo.application.keybinding.utils.KeybindingResolver;
import io.github.gerarc.arqueo.domain.keybinding.api.ListKeybindingsServicePort;
import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingEntry;
import io.github.gerarc.arqueo.domain.keybinding.spi.KeybindingQueryPort;

import java.util.List;
import java.util.Objects;

/** Lists every registered action with the shortcut it has now. */
public final class ListKeybindingsUseCase implements ListKeybindingsServicePort {

    private final KeybindingRegistry registry;
    private final KeybindingQueryPort queries;

    public ListKeybindingsUseCase(KeybindingRegistry registry, KeybindingQueryPort queries) {
        this.registry = Objects.requireNonNull(registry, "registry");
        this.queries = Objects.requireNonNull(queries, "queries");
    }

    @Override
    public List<KeybindingEntry> listKeybindings() {
        return KeybindingResolver.resolve(registry.actions(), queries.findAll());
    }
}
