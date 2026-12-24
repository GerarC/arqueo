package io.github.gerarc.arqueo.application.keybinding.plugin;

import io.github.gerarc.arqueo.application.keybinding.usecase.ListKeybindingsUseCase;
import io.github.gerarc.arqueo.application.keybinding.usecase.ResetKeybindingsUseCase;
import io.github.gerarc.arqueo.application.keybinding.usecase.SetKeybindingUseCase;
import io.github.gerarc.arqueo.domain.keybinding.api.ListKeybindingsServicePort;
import io.github.gerarc.arqueo.domain.keybinding.api.ResetKeybindingsServicePort;
import io.github.gerarc.arqueo.domain.keybinding.api.SetKeybindingServicePort;
import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

/** System plugin "keybinding": builds the use cases of the feature and offers them as services. */
public final class KeybindingPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("keybinding", "1", "Keybinding");
    }

    @Override
    public void configure(Registry registry) {
        registry.provide(ListKeybindingsServicePort.class)
                .with(ListKeybindingsUseCase.class);
        registry.provide(SetKeybindingServicePort.class)
                .with(SetKeybindingUseCase.class);
        registry.provide(ResetKeybindingsServicePort.class)
                .with(ResetKeybindingsUseCase.class);
    }
}
