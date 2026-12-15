package io.github.gerarc.arqueo.plugins.copydate;

import io.github.gerarc.arqueo.pluginapi.domain.plugin.spi.ArqueoPlugin;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.api.PluginContext;
import io.github.gerarc.arqueo.pluginapi.domain.action.model.ActionContribution;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;

import java.time.LocalDate;
import java.util.Optional;

/** Copies today's date (yyyy-MM-dd) to the clipboard; handy when filling in the date filter or a note. */
public final class CopyDatePlugin implements ArqueoPlugin {

    @Override
    public void register(PluginContext context) {
        context.contribute(new ActionContribution("copydate.copy", "Copy today's date",
                Optional.of("ctrl+alt+KeyD"), () -> {
                    ClipboardContent content = new ClipboardContent();
                    content.putString(LocalDate.now().toString());
                    Clipboard.getSystemClipboard().setContent(content);
                }));
    }
}
