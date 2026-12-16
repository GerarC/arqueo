package io.github.gerarc.arqueo.infrastructure.drivenadapters.taxparameters.plugin;

import io.github.gerarc.arqueo.domain.storage.model.StorageLocation;
import io.github.gerarc.arqueo.domain.tax.spi.TaxParametersPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.taxparameters.parameters.adapter.FileTaxParametersAdapter;
import io.github.gerarc.arqueo.kernelapi.plugin.api.PluginContext;
import io.github.gerarc.arqueo.kernelapi.plugin.model.PluginDescriptor;
import io.github.gerarc.arqueo.kernelapi.plugin.spi.Plugin;

/** System plugin "tax-parameters": keeps the yearly tax parameters in files next to the database. */
public final class TaxParametersPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("tax-parameters", "1", "Tax parameter files");
    }

    @Override
    public void start(PluginContext context) {
        StorageLocation storage = context.service(StorageLocation.class);
        context.provide(TaxParametersPort.class, new FileTaxParametersAdapter(storage.folder().resolve("tax")));
    }
}
