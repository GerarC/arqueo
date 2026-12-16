package io.github.gerarc.arqueo.application.taxentry.plugin;

import io.github.gerarc.arqueo.application.taxentry.usecase.AddTaxEntryUseCase;
import io.github.gerarc.arqueo.application.taxentry.usecase.ListTaxEntriesUseCase;
import io.github.gerarc.arqueo.application.taxentry.usecase.RemoveTaxEntryUseCase;
import io.github.gerarc.arqueo.application.taxentry.usecase.UpdateTaxEntryUseCase;
import io.github.gerarc.arqueo.application.taxentry.utils.TaxEntryEntitySource;
import io.github.gerarc.arqueo.domain.coverage.api.ListYearsServicePort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.domain.taxentry.api.AddTaxEntryServicePort;
import io.github.gerarc.arqueo.domain.taxentry.api.ListTaxEntriesServicePort;
import io.github.gerarc.arqueo.domain.taxentry.api.RemoveTaxEntryServicePort;
import io.github.gerarc.arqueo.domain.taxentry.api.UpdateTaxEntryServicePort;
import io.github.gerarc.arqueo.domain.taxentry.spi.TaxEntryCommandPort;
import io.github.gerarc.arqueo.domain.taxentry.spi.TaxEntryQueryPort;
import io.github.gerarc.arqueo.kernelapi.plugin.api.PluginContext;
import io.github.gerarc.arqueo.kernelapi.plugin.model.PluginDescriptor;
import io.github.gerarc.arqueo.kernelapi.plugin.spi.Plugin;

import static io.github.gerarc.arqueo.domain.data.utils.constants.DataExtensionPoints.ENTITY_SOURCE;

/** System plugin "taxentry": builds the use cases of the feature and offers them as services. */
public final class TaxentryPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("taxentry", "1", "Taxentry").requiring("coverage", "persistence");
    }

    @Override
    public void start(PluginContext context) {
        TaxEntryCommandPort taxEntryCommandPort = context.service(TaxEntryCommandPort.class);
        ClockPort clockPort = context.service(ClockPort.class);
        AddTaxEntryServicePort addTaxEntryServicePort = new AddTaxEntryUseCase(taxEntryCommandPort, clockPort);
        context.provide(AddTaxEntryServicePort.class, addTaxEntryServicePort);
        RemoveTaxEntryServicePort removeTaxEntryServicePort = new RemoveTaxEntryUseCase(taxEntryCommandPort, clockPort);
        context.provide(RemoveTaxEntryServicePort.class, removeTaxEntryServicePort);
        UpdateTaxEntryServicePort updateTaxEntryServicePort = new UpdateTaxEntryUseCase(taxEntryCommandPort, clockPort);
        context.provide(UpdateTaxEntryServicePort.class, updateTaxEntryServicePort);
        TaxEntryQueryPort taxEntryQueryPort = context.service(TaxEntryQueryPort.class);
        ListTaxEntriesServicePort listTaxEntriesServicePort = new ListTaxEntriesUseCase(taxEntryQueryPort);
        context.provide(ListTaxEntriesServicePort.class, listTaxEntriesServicePort);
        ListYearsServicePort listYearsServicePort = context.service(ListYearsServicePort.class);
        context.contribute(ENTITY_SOURCE, new TaxEntryEntitySource(listYearsServicePort, listTaxEntriesServicePort));
    }
}
