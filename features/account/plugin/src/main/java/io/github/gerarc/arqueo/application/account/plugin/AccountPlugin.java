package io.github.gerarc.arqueo.application.account.plugin;

import io.github.gerarc.arqueo.application.account.usecase.LinkPreviousAccountUseCase;
import io.github.gerarc.arqueo.application.account.usecase.UpdateAccountAliasUseCase;
import io.github.gerarc.arqueo.application.account.extension.AccountAliasWriter;
import io.github.gerarc.arqueo.domain.account.api.LinkPreviousAccountServicePort;
import io.github.gerarc.arqueo.domain.account.api.UpdateAccountAliasServicePort;
import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

import static io.github.gerarc.arqueo.domain.data.utils.constants.DataExtensionPoints.ENTITY_WRITER;

/** System plugin "accounts": renaming an account and linking it to the one it continues. */
public final class AccountPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("accounts", "1", "Accounts");
    }

    @Override
    public void configure(Registry registry) {
        registry.provide(UpdateAccountAliasServicePort.class)
                .with(UpdateAccountAliasUseCase.class);
        registry.provide(LinkPreviousAccountServicePort.class)
                .with(LinkPreviousAccountUseCase.class);
        registry.contribute(ENTITY_WRITER)
                .with(AccountAliasWriter.class);
    }
}
