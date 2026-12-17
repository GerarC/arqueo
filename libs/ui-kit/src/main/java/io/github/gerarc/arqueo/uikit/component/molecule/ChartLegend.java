package io.github.gerarc.arqueo.uikit.component.molecule;

import io.github.gerarc.arqueo.uikit.util.text.KitText;
import io.github.gerarc.arqueo.uikit.util.text.KitTexts;
import io.github.gerarc.arqueo.uikit.util.tooltip.QuickTooltip;
import javafx.geometry.Orientation;
import javafx.scene.AccessibleRole;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.OverrunStyle;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ChartLegendConstants.ENTRY_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ChartLegendConstants.NAME_MAX_WIDTH;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ChartLegendConstants.OFF;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ChartLegendConstants.SHOW_ALL_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ChartLegendConstants.SOLO_CLICKS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ChartLegendConstants.STYLE_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ChartLegendConstants.SWATCH_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ChartLegendConstants.SWATCH_SIZE;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ChartLegendConstants.VERTICAL_WRAP;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.L;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.XS;

/**
 * The legend of a chart: a small square in the colour of each series followed by its name. The squares take their
 * colour from the given style classes, the same ones the chart gives the series, so both always agree.
 *
 * <p>It is also a control for charts with many series. Pointing at an entry, or moving the keyboard focus to it,
 * reports its index (so the chart can highlight that series; -1 when the pointer or the focus leaves). Clicking an
 * entry, or pressing Enter or Space on it, reports it too (so the chart can hide or show it); a double click (or
 * Shift+Enter) keeps only that series, and a "show all" link appears while any series is hidden. The tooltip tells the
 * user that entries can be pressed.
 */
public final class ChartLegend extends FlowPane {

    private final List<HBox> entries = new ArrayList<>();
    private final List<Boolean> hidden = new ArrayList<>();
    private final List<String> names = new ArrayList<>();
    private final Button showAll = new Button(KitTexts.get(KitText.SHOW_ALL));
    private IntConsumer onHover = index -> { };
    private IntConsumer onClick = index -> { };
    private boolean clickable;

    public ChartLegend() {
        super(L, XS);
        getStyleClass().add(STYLE_CLASS);
        showAll.getStyleClass().add(SHOW_ALL_CLASS);
        showAll.setOnAction(event -> showAll());
        refreshShowAll();
    }

    /** Lays the entries out in one column (for the side of a chart) or in a wrapping row (above it). */
    public void setVertical(boolean vertical) {
        setOrientation(vertical ? Orientation.VERTICAL : Orientation.HORIZONTAL);
        setPrefWrapLength(vertical ? VERTICAL_WRAP : USE_COMPUTED_SIZE);
    }

    public void setOnEntryHover(IntConsumer handler) {
        this.onHover = handler;
    }

    public void setOnEntryClick(IntConsumer handler) {
        this.onClick = handler;
        this.clickable = true;
    }

    /**
     * Replaces the entries; both lists have one element per series, in the same order.
     *
     * @throws IllegalArgumentException when the lists differ in size
     */
    public void setEntries(List<String> seriesNames, List<String[]> swatchStyleClasses) {
        if (seriesNames.size() != swatchStyleClasses.size()) {
            throw new IllegalArgumentException("A legend needs one swatch style per name: " + seriesNames.size()
                    + " names but " + swatchStyleClasses.size() + " styles");
        }
        getChildren().clear();
        entries.clear();
        hidden.clear();
        names.clear();
        for (int i = 0; i < seriesNames.size(); i++) {
            HBox entry = entry(i, seriesNames.get(i), swatchStyleClasses.get(i));
            entries.add(entry);
            hidden.add(false);
            names.add(seriesNames.get(i));
            getChildren().add(entry);
        }
        getChildren().add(showAll);
        refreshShowAll();
        setManaged(!seriesNames.isEmpty());
        setVisible(!seriesNames.isEmpty());
    }

    /** Marks an entry as hidden in the chart (shown crossed out and faded); an unknown index is ignored. */
    public void setHidden(int index, boolean value) {
        if (index < 0 || index >= entries.size()) {
            return;
        }
        hidden.set(index, value);
        entries.get(index).pseudoClassStateChanged(OFF, value);
        entries.get(index).setAccessibleText(accessibleName(index));
        refreshShowAll();
    }

    private HBox entry(int index, String name, String[] swatchStyles) {
        Region swatch = new Region();
        swatch.getStyleClass().add(SWATCH_CLASS);
        swatch.getStyleClass().addAll(swatchStyles);
        swatch.setMinSize(SWATCH_SIZE, SWATCH_SIZE);
        swatch.setPrefSize(SWATCH_SIZE, SWATCH_SIZE);
        swatch.setMaxSize(SWATCH_SIZE, SWATCH_SIZE);
        Label label = new Label(name);
        label.getStyleClass().addAll("uk-muted", "uk-text-label");
        label.setMaxWidth(NAME_MAX_WIDTH);
        // Account names share their start and differ at the end, so the middle is what gets cut.
        label.setTextOverrun(OverrunStyle.CENTER_ELLIPSIS);
        HBox entry = new HBox(S, swatch, label);
        entry.getStyleClass().add(ENTRY_CLASS);
        entry.setFocusTraversable(true);
        entry.setAccessibleRole(AccessibleRole.TOGGLE_BUTTON);
        entry.setAccessibleText(name);
        String tip = clickable ? name + System.lineSeparator() + KitTexts.get(KitText.LEGEND_HINT) : name;
        QuickTooltip.install(entry, tip);
        if (clickable) {
            entry.setCursor(Cursor.HAND);
        }
        entry.setOnMouseEntered(event -> onHover.accept(index));
        entry.setOnMouseExited(event -> {
            if (!entry.isFocused()) {
                onHover.accept(-1);
            }
        });
        entry.focusedProperty().addListener((observable, previous, focused) -> onHover.accept(focused ? index : -1));
        entry.setOnMouseClicked(event -> {
            if (event.getClickCount() == SOLO_CLICKS) {
                solo(index);
            } else {
                onClick.accept(index);
            }
        });
        entry.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER || event.getCode() == KeyCode.SPACE) {
                if (event.isShiftDown()) {
                    solo(index);
                } else {
                    onClick.accept(index);
                }
                event.consume();
            }
        });
        return entry;
    }

    /** Shows this series and hides every other one, asking the chart through the click handler. */
    private void solo(int index) {
        if (hidden.get(index)) {
            onClick.accept(index);
        }
        for (int other = 0; other < entries.size(); other++) {
            if (other != index && !hidden.get(other)) {
                onClick.accept(other);
            }
        }
    }

    private void showAll() {
        for (int index = 0; index < entries.size(); index++) {
            if (hidden.get(index)) {
                onClick.accept(index);
            }
        }
    }

    private String accessibleName(int index) {
        return hidden.get(index) ? names.get(index) + ", " + KitTexts.get(KitText.LEGEND_HIDDEN) : names.get(index);
    }

    private void refreshShowAll() {
        boolean any = hidden.contains(Boolean.TRUE);
        showAll.setVisible(any);
        showAll.setManaged(any);
    }
}
