package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.model.ViewMode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.controller.ActiveFiltersController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.controller.MovementFiltersController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.controller.NavigationController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.AccountNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.InstitutionNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.NavNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.YearNode;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * What the tree has selected and the accounts the filter views are limited to because of it: the selected account,
 * the accounts of the selected institution, or none (every account) for a year or nothing.
 */
public final class ViewScope {

    private final Messages messages;
    private final NavigationController navigation;
    private final ActiveFiltersController activeFilters;
    private final MovementFiltersController movementFilters;
    private final Supplier<ViewMode> mode;
    private final Consumer<Set<UUID>> onScopeChanged;
    private NavNode shown;
    private Set<UUID> applied = Set.of();

    /** @param onScopeChanged runs with the new accounts when the selection changed them */
    public ViewScope(Messages messages, NavigationController navigation, ActiveFiltersController activeFilters,
            MovementFiltersController movementFilters, Supplier<ViewMode> mode, Consumer<Set<UUID>> onScopeChanged) {
        this.messages = messages;
        this.navigation = navigation;
        this.activeFilters = activeFilters;
        this.movementFilters = movementFilters;
        this.mode = mode;
        this.onScopeChanged = onScopeChanged;
    }

    /** The selected node of the tree, or null before the first selection. */
    public NavNode shown() {
        return shown;
    }

    public void show(NavNode node) {
        this.shown = node;
    }

    public Set<UUID> accounts() {
        return switch (shown) {
            case null -> Set.of();
            case YearNode ignored -> Set.of();
            case InstitutionNode institution -> accountIds(institution);
            case AccountNode account -> Set.of(account.accountId());
        };
    }

    public Set<UUID> accountIds(InstitutionNode institution) {
        return navigation.accountsOf(institution.year(), institution.institutionCode()).stream()
                .map(AccountNode::accountId).collect(Collectors.toSet());
    }

    /**
     * Tells the chips strip which account or institution limits the filter views. While the accounts content is on
     * screen the tree itself shows the selection, so no chip is needed.
     */
    public void updateLabel() {
        String text = switch (shown) {
            case null -> null;
            case YearNode ignored -> null;
            case InstitutionNode institution -> messages.get("filters.chip.institution", institution.label());
            case AccountNode account -> messages.get("filters.chip.account", account.label());
        };
        ViewMode current = mode.get();
        activeFilters.setScope(current == ViewMode.ACCOUNTS || current == ViewMode.SETTINGS ? null : text);
        // The movement filters only mean something while a movements table can be on screen.
        boolean movementsPossible = current == ViewMode.ACCOUNTS;
        movementFilters.root().setVisible(movementsPossible);
        movementFilters.root().setManaged(movementsPossible);
    }

    /** Reloads the views when the selection of the tree changed the accounts they are limited to. */
    public void mayHaveChanged() {
        updateLabel();
        Set<UUID> now = accounts();
        if (!now.equals(applied)) {
            applied = now;
            onScopeChanged.accept(now);
        }
    }

    /** Removes the account or institution limit by selecting the year of the current selection. */
    public void clear() {
        if (shown != null) {
            navigation.select(new YearNode(shown.year()));
        }
    }
}
