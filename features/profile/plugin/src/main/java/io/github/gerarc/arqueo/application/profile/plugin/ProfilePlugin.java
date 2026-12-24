package io.github.gerarc.arqueo.application.profile.plugin;

import io.github.gerarc.arqueo.application.profile.usecase.BuildSpendingProfileUseCase;
import io.github.gerarc.arqueo.domain.profile.api.BuildSpendingProfileServicePort;
import io.github.gerarc.arqueo.application.profile.usecase.GetFinancialProfileUseCase;
import io.github.gerarc.arqueo.domain.profile.api.GetFinancialProfileServicePort;
import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

/** System plugin "profile": builds the use cases of the feature and offers them as services. */
public final class ProfilePlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("profile", "1", "Profile");
    }

    @Override
    public void configure(Registry registry) {
        registry.provide(BuildSpendingProfileServicePort.class)
                .with(BuildSpendingProfileUseCase.class);
        registry.provide(GetFinancialProfileServicePort.class)
                .with(GetFinancialProfileUseCase.class);
    }
}
