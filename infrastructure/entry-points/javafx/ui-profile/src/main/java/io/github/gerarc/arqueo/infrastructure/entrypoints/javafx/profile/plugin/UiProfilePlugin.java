package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.plugin;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.controller.ProfileUiModule;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiExtensionPoints;
import io.github.gerarc.arqueo.domain.classification.api.ListCategoriesServicePort;
import io.github.gerarc.arqueo.domain.profile.api.GetFinancialProfileServicePort;
import io.github.gerarc.arqueo.domain.shared.api.PluginContext;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

/** UI plugin "ui-profile": the deterministic financial profile. */
public final class UiProfilePlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("ui-profile", "1", "Profile views").requiring("profile", "classification");
    }

    @Override
    public void start(PluginContext context) {
        GetFinancialProfileServicePort profile = context.service(GetFinancialProfileServicePort.class);
        ListCategoriesServicePort categories = context.service(ListCategoriesServicePort.class);
        context.contribute(UiExtensionPoints.MODULE, ui -> new ProfileUiModule(profile, categories, ui));
    }
}
