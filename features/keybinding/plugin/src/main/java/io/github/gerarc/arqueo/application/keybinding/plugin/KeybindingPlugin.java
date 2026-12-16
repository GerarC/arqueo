package io.github.gerarc.arqueo.application.keybinding.plugin;

import io.github.gerarc.arqueo.application.keybinding.usecase.ListKeybindingsUseCase;
import io.github.gerarc.arqueo.application.keybinding.usecase.ResetKeybindingsUseCase;
import io.github.gerarc.arqueo.application.keybinding.usecase.SetKeybindingUseCase;
import io.github.gerarc.arqueo.application.keybinding.utils.KeybindingRegistry;
import io.github.gerarc.arqueo.domain.keybinding.api.ListKeybindingsServicePort;
import io.github.gerarc.arqueo.domain.keybinding.api.ResetKeybindingsServicePort;
import io.github.gerarc.arqueo.domain.keybinding.api.SetKeybindingServicePort;
import io.github.gerarc.arqueo.domain.keybinding.spi.KeybindingCommandPort;
import io.github.gerarc.arqueo.domain.keybinding.spi.KeybindingQueryPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.kernelapi.plugin.api.PluginContext;
import io.github.gerarc.arqueo.kernelapi.plugin.model.PluginDescriptor;
import io.github.gerarc.arqueo.kernelapi.plugin.spi.Plugin;

/** System plugin "keybinding": builds the use cases of the feature and offers them as services. */
public final class KeybindingPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("keybinding", "1", "Keybinding").requiring("persistence");
    }

    @Override
    public void start(PluginContext context) {
        KeybindingRegistry keybindingRegistry = context.service(KeybindingRegistry.class);
        KeybindingQueryPort keybindingQueryPort = context.service(KeybindingQueryPort.class);
        ListKeybindingsServicePort listKeybindingsServicePort = new ListKeybindingsUseCase(keybindingRegistry, keybindingQueryPort);
        context.provide(ListKeybindingsServicePort.class, listKeybindingsServicePort);
        KeybindingCommandPort keybindingCommandPort = context.service(KeybindingCommandPort.class);
        ClockPort clockPort = context.service(ClockPort.class);
        SetKeybindingServicePort setKeybindingServicePort = new SetKeybindingUseCase(keybindingRegistry, keybindingQueryPort, keybindingCommandPort, clockPort);
        context.provide(SetKeybindingServicePort.class, setKeybindingServicePort);
        ResetKeybindingsServicePort resetKeybindingsServicePort = new ResetKeybindingsUseCase(keybindingCommandPort, clockPort);
        context.provide(ResetKeybindingsServicePort.class, resetKeybindingsServicePort);
    }
}
