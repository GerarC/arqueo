package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.plugin;

import java.nio.file.Path;
import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.model.StorageLocation;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiExtensionPoints;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.controller.TaxUiModule;

/** UI plugin "ui-tax": The tax working report window: an action other parts of the window can run. */
public final class UiTaxPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("ui-tax", "1", "Tax views");
    }

    @Override
    public void configure(Registry registry) {
        registry.bind(Path.class)
                .from(StorageLocation.class, storage -> storage.folder().resolve("tax"));
        registry.contribute(UiExtensionPoints.MODULE).creating(TaxUiModule.class);
    }
}
