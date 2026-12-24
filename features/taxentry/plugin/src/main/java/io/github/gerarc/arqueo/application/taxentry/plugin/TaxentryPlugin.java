package io.github.gerarc.arqueo.application.taxentry.plugin;

import io.github.gerarc.arqueo.application.taxentry.usecase.AddTaxEntryUseCase;
import io.github.gerarc.arqueo.application.taxentry.usecase.ListTaxEntriesUseCase;
import io.github.gerarc.arqueo.application.taxentry.usecase.RemoveTaxEntryUseCase;
import io.github.gerarc.arqueo.application.taxentry.usecase.UpdateTaxEntryUseCase;
import io.github.gerarc.arqueo.application.taxentry.extension.TaxEntryEntitySource;
import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;
import io.github.gerarc.arqueo.domain.taxentry.api.AddTaxEntryServicePort;
import io.github.gerarc.arqueo.domain.taxentry.api.ListTaxEntriesServicePort;
import io.github.gerarc.arqueo.domain.taxentry.api.RemoveTaxEntryServicePort;
import io.github.gerarc.arqueo.domain.taxentry.api.UpdateTaxEntryServicePort;

import static io.github.gerarc.arqueo.domain.data.utils.constants.DataExtensionPoints.ENTITY_SOURCE;

/** System plugin "taxentry": builds the use cases of the feature and offers them as services. */
public final class TaxentryPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("taxentry", "1", "Taxentry");
    }

    @Override
    public void configure(Registry registry) {
        registry.provide(AddTaxEntryServicePort.class)
                .with(AddTaxEntryUseCase.class);
        registry.provide(RemoveTaxEntryServicePort.class)
                .with(RemoveTaxEntryUseCase.class);
        registry.provide(UpdateTaxEntryServicePort.class)
                .with(UpdateTaxEntryUseCase.class);
        registry.provide(ListTaxEntriesServicePort.class)
                .with(ListTaxEntriesUseCase.class);
        registry.contribute(ENTITY_SOURCE)
                .with(TaxEntryEntitySource.class);
    }
}
