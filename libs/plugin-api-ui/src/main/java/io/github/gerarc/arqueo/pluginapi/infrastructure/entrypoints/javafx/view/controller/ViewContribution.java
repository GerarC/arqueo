package io.github.gerarc.arqueo.pluginapi.infrastructure.entrypoints.javafx.view.controller;

import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Platform;
import javafx.scene.Node;

import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;

import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.KIND_VIEW;

/**
 * Adds a view to the main area of the desktop application: an entry in the views menu that shows the node the factory
 * builds. The factory runs on the JavaFX thread the first time the view is opened, and its result is kept. To get data,
 * ask the {@code PluginContext} for the read ports your permissions allow (during {@code register}) and call them off
 * the JavaFX thread, then update the node on it. A view that throws while it is built is replaced by a notice.
 *
 * @param id      identifier, unique among views and not one of the application's own
 * @param title   the name in the views menu
 * @param factory builds the content of the view
 */
public record ViewContribution(String id, String title, Supplier<Node> factory) implements Contribution {

    public ViewContribution {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(factory, "factory");
    }

    @Override
    public String kind() {
        return KIND_VIEW;
    }

    /** Views are drawn with JavaFX: desktop only. */
    @Override
    public Set<Platform> platforms() {
        return Set.of(Platform.DESKTOP);
    }
}
