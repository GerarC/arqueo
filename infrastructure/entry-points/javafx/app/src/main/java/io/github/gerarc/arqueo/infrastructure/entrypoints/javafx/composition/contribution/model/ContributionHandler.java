package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.model;

import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;

import java.util.List;
import java.util.Set;

/**
 * Takes one kind of plugin contribution to the system that owns it. A new kind of contribution is one more handler,
 * listed once in the composition root; nothing else routes contributions.
 */
public interface ContributionHandler {

    /** The kind it handles, as {@link Contribution#kind()} names it. */
    String kind();

    /** The ids of this kind the application already uses; a plugin may not take them. Asked once, at start. */
    Set<String> reservedIds();

    /**
     * The contributions of this kind of every running plugin, in plugin file order. Each call replaces what the
     * previous one put in use, so a plugin that stopped is simply missing from the list.
     */
    void apply(List<Contribution> contributions);
}
