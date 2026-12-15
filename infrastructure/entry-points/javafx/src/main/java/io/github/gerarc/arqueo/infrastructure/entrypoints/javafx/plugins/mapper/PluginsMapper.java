package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.mapper;

import io.github.gerarc.arqueo.domain.plugin.model.PluginInfo;
import io.github.gerarc.arqueo.domain.plugin.model.PluginStatus;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.viewmodel.PluginVm;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.utils.constants.PluginsConstants.PERMISSION_KEY_PREFIX;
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

    /**
     * The text of a permission of the plugin contract: {@code READ_MOVEMENTS} is looked up as
     * {@code settings.plugins.permission.readMovements}. A permission without text is shown by its name.
     */
    private String permissionLabel(String permission) {
        StringBuilder key = new StringBuilder(PERMISSION_KEY_PREFIX);
        boolean upperNext = false;
        for (char c : permission.toLowerCase(Locale.ROOT).toCharArray()) {
            if (c == '_') {
                upperNext = true;
            } else {
                key.append(upperNext ? Character.toUpperCase(c) : c);
                upperNext = false;
            }
        }
        return messages.find(key.toString()).orElse(permission);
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
