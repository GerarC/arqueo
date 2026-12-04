package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.controller.component;

import io.github.gerarc.arqueo.domain.movement.model.MovementDirection;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.viewmodel.AccountRef;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.presenter.QueryMovementsPresenter;
import io.github.gerarc.arqueo.uikit.component.molecule.SegmentedToggle;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.FlowPane;
import javafx.util.StringConverter;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.utils.constants.MovementsControllerConstants.ALL_ACCOUNTS;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.M;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/** The direction toggle, the account filter (combined screen only) and the export button; changes go to the presenter. */
public final class MovementsFilterBar {

    private final boolean combined;
    private final SegmentedToggle<MovementDirection> direction;
    private final ComboBox<AccountRef> accountFilter = new ComboBox<>();
    private final Button export = new Button();
    private final FlowPane root;
    private boolean restoring;

    public MovementsFilterBar(Messages messages, EnumLabels labels, QueryMovementsPresenter presenter,
            boolean combined) {
        this.combined = combined;
        direction = new SegmentedToggle<>(List.of(MovementDirection.values()), labels::direction);
        root = new FlowPane(M, S, direction);
        export.setText(messages.get("export.csv"));
        export.setTooltip(new Tooltip(messages.get("export.csv.tooltip")));
        if (combined) {
            accountFilter.setConverter(new StringConverter<>() {
                @Override
                public String toString(AccountRef ref) {
                    if (ref == null || ref == ALL_ACCOUNTS) {
                        return messages.get(presenter.scope().isEmpty()
                                ? "filters.account.all" : "filters.account.allOfEntity");
                    }
                    return ref.label();
                }

                @Override
                public AccountRef fromString(String text) {
                    return null;
                }
            });
            accountFilter.getItems().setAll(ALL_ACCOUNTS);
            accountFilter.setValue(ALL_ACCOUNTS);
            root.getChildren().add(accountFilter);
        }
        root.getChildren().add(export);
        direction.selectedProperty().addListener((observable, previous, chosen) -> {
            if (!restoring && chosen != null) {
                presenter.setDirection(chosen);
            }
        });
        accountFilter.valueProperty().addListener((observable, previous, chosen) -> {
            if (!restoring && chosen != null) {
                presenter.setAccount(Optional.ofNullable(chosen.accountId()));
            }
        });
    }

    public FlowPane node() {
        return root;
    }

    /** Shows the direction again without querying. */
    public void restore(MovementDirection chosen) {
        restoring = true;
        direction.setSelected(chosen);
        restoring = false;
    }

    /** Back to "all" in both filters, without querying. */
    public void reset() {
        restoring = true;
        direction.setSelected(MovementDirection.ALL);
        accountFilter.setValue(ALL_ACCOUNTS);
        restoring = false;
    }

    /** Chooses the direction and lets the presenter query. */
    public void select(MovementDirection chosen) {
        direction.setSelected(chosen);
    }

    public void setOnExport(Runnable handler) {
        export.setOnAction(event -> handler.run());
    }

    /** The accounts of the account filter (combined screen only); {@code chosen} is the one selected. */
    public void setAccounts(List<AccountRef> accounts, Optional<UUID> chosen) {
        if (!combined) {
            return;
        }
        List<AccountRef> items = new ArrayList<>();
        items.add(ALL_ACCOUNTS);
        items.addAll(accounts);
        restoring = true;
        accountFilter.getItems().setAll(items);
        // Through null so the box shows its text again even when the chosen item is the same (the "all" text
        // depends on whether the table is limited to an institution).
        accountFilter.setValue(null);
        accountFilter.setValue(items.stream()
                .filter(ref -> chosen.isPresent() && chosen.get().equals(ref.accountId()))
                .findFirst().orElse(ALL_ACCOUNTS));
        restoring = false;
    }
}
