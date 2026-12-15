package io.github.gerarc.arqueo.pluginapi.domain.account.api;

import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.PluginPermission;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.RequiresPermission;

import io.github.gerarc.arqueo.pluginapi.domain.account.model.AccountCoverageInfo;

import java.util.List;

/** Read-only view of the periods the statements of each account cover. Needs {@code READ_ACCOUNTS}. */
@RequiresPermission(PluginPermission.READ_ACCOUNTS)
public interface ReadAccountCoverageServicePort {

    /** One entry per account with statements in that year. */
    List<AccountCoverageInfo> coverage(int year);
}
