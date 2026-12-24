package io.github.gerarc.arqueo.infrastructure.drivenadapters.taxparameters.plugin;

import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.model.StorageLocation;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;
import io.github.gerarc.arqueo.domain.tax.spi.TaxParametersPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.taxparameters.parameters.adapter.FileTaxParametersAdapter;

/** System plugin "tax-parameters": keeps the yearly tax parameters in files next to the database. */
public final class TaxParametersPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("tax-parameters", "1", "Tax parameter files");
    }

    @Override
    public void configure(Registry registry) {
        registry.provide(TaxParametersPort.class)
                .from(StorageLocation.class, storage -> new FileTaxParametersAdapter(storage.folder().resolve("tax")));
    }
}
