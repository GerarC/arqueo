package io.github.gerarc.arqueo.application.account.plugin;

import io.github.gerarc.arqueo.application.account.usecase.LinkPreviousAccountUseCase;
import io.github.gerarc.arqueo.application.account.usecase.UpdateAccountAliasUseCase;
import io.github.gerarc.arqueo.application.account.utils.AccountAliasWriter;
import io.github.gerarc.arqueo.domain.account.api.LinkPreviousAccountServicePort;
import io.github.gerarc.arqueo.domain.account.api.UpdateAccountAliasServicePort;
import io.github.gerarc.arqueo.domain.account.spi.AccountCommandPort;
import io.github.gerarc.arqueo.domain.account.spi.AccountQueryPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.kernelapi.plugin.api.PluginContext;
import io.github.gerarc.arqueo.kernelapi.plugin.model.PluginDescriptor;
import io.github.gerarc.arqueo.kernelapi.plugin.spi.Plugin;

import static io.github.gerarc.arqueo.domain.data.utils.constants.DataExtensionPoints.ENTITY_WRITER;

/** System plugin "accounts": renaming an account and linking it to the one it continues. */
public final class AccountPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("accounts", "1", "Accounts").requiring("persistence");
    }

    @Override
    public void start(PluginContext context) {
        AccountCommandPort commands = context.service(AccountCommandPort.class);
        AccountQueryPort queries = context.service(AccountQueryPort.class);
        ClockPort clock = context.service(ClockPort.class);
        UpdateAccountAliasServicePort alias = new UpdateAccountAliasUseCase(commands, queries, clock);
        context.provide(UpdateAccountAliasServicePort.class, alias);
        context.provide(LinkPreviousAccountServicePort.class, new LinkPreviousAccountUseCase(commands, queries, clock));
        context.contribute(ENTITY_WRITER, new AccountAliasWriter(alias, queries));
    }
}
