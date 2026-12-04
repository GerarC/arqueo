package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.balance.controller.component;

import io.github.gerarc.arqueo.uikit.component.molecule.SegmentedToggle;
import javafx.scene.layout.HBox;

import java.util.List;
import java.util.function.Consumer;

/** A selector of the currency, shown only when the account has several. */
public final class CurrencyToggleRow extends HBox {

    private boolean updating;

    public CurrencyToggleRow() {
        setManaged(false);
        setVisible(false);
    }

    /** Shows the toggle for the codes (hidden when there is one or none) with the selected one; reports user choices. */
    public void show(List<String> codes, String selected, Consumer<String> onChosen) {
        boolean several = codes.size() > 1;
        getChildren().clear();
        setManaged(several);
        setVisible(several);
        if (!several) {
            return;
        }
        SegmentedToggle<String> toggle = new SegmentedToggle<>(codes, code -> code);
        updating = true;
        toggle.setSelected(selected);
        updating = false;
        toggle.selectedProperty().addListener((observable, previous, code) -> {
            if (!updating && code != null) {
                onChosen.accept(code);
            }
        });
        getChildren().add(toggle);
    }
}
