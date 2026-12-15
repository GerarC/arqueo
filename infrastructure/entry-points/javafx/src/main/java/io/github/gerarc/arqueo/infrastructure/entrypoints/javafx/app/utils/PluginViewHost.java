package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.utils;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.pluginapi.infrastructure.entrypoints.javafx.view.controller.ViewContribution;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

/**
 * A view of a plugin as the window holds it: it builds the content the first time it is asked for and keeps it. A view
 * that throws while it is built is replaced by a notice, so one plugin cannot break the window.
 */
public final class PluginViewHost {

    private static final System.Logger LOG = System.getLogger(PluginViewHost.class.getName());

    private final ViewContribution contribution;
    private final Messages messages;
    private Node node;

    public PluginViewHost(ViewContribution contribution, Messages messages) {
        this.contribution = contribution;
        this.messages = messages;
    }

    public String id() {
        return contribution.id();
    }

    public String title() {
        return contribution.title();
    }

    /** The content of the view; built on first use. */
    public Node node() {
        if (node == null) {
            node = build();
        }
        return node;
    }

    private Node build() {
        try {
            Node built = contribution.factory().get();
            if (built != null) {
                return built;
            }
        } catch (RuntimeException | LinkageError e) {
            LOG.log(System.Logger.Level.WARNING, "The plugin view " + id() + " failed", e);
        }
        Label failed = new Label(messages.get("plugin.view.failed", title()));
        failed.setWrapText(true);
        failed.getStyleClass().add("uk-muted");
        return new StackPane(failed);
    }
}
