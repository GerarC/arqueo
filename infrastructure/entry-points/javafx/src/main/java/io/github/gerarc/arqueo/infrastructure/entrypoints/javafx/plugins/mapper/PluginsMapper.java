package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.mapper;

import io.github.gerarc.arqueo.domain.plugin.model.PluginInfo;
import io.github.gerarc.arqueo.domain.plugin.model.PluginPermission;
import io.github.gerarc.arqueo.domain.plugin.model.PluginStatus;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.viewmodel.PluginVm;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.utils.constants.PluginsConstants.SHORT_HASH_LENGTH;

/** Turns the plugins of the domain into what the Settings card shows. */
public final class PluginsMapper {

    private final Messages messages;
    private final CodeMessages codes;

    public PluginsMapper(Messages messages) {
        this.messages = messages;
        this.codes = new CodeMessages(messages);
    }

    public List<PluginVm> map(List<PluginInfo> plugins) {
        return plugins.stream().map(this::map).toList();
    }

    private String permissionLabel(PluginPermission permission) {
        return switch (permission) {
            case READ_MOVEMENTS -> messages.get("settings.plugins.permission.readMovements");
            case READ_ACCOUNTS -> messages.get("settings.plugins.permission.readAccounts");
            case READ_REPORTS -> messages.get("settings.plugins.permission.readReports");
        };
    }

    private PluginVm map(PluginInfo plugin) {
        String hash = plugin.sha256();
        String title = plugin.version().isEmpty() ? plugin.name() : plugin.name() + " " + plugin.version();
        return new PluginVm(hash, plugin.fileName(), title, hash.substring(0, Math.min(SHORT_HASH_LENGTH, hash.length())),
                String.join(", ", plugin.contributions()),
                plugin.permissions().stream().map(this::permissionLabel)
                        .collect(Collectors.joining(", ")),
                plugin.status(), plugin.reason().map(reason -> codes.describe(reason, Map.of())).orElse(""),
                plugin.approved(), !plugin.approved() && plugin.status() != PluginStatus.INCOMPATIBLE_API,
                plugin.approved() != (plugin.status() == PluginStatus.LOADED));
    }
}
