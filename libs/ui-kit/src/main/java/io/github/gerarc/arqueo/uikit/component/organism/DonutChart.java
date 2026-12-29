package io.github.gerarc.arqueo.uikit.component.organism;

import io.github.gerarc.arqueo.uikit.component.organism.model.DonutSlice;
import io.github.gerarc.arqueo.uikit.component.organism.utils.FocusTooltip;
import io.github.gerarc.arqueo.uikit.util.text.KitText;
import io.github.gerarc.arqueo.uikit.util.text.KitTexts;
import io.github.gerarc.arqueo.uikit.util.tooltip.QuickTooltip;
import javafx.scene.layout.GridPane;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.text.TextAlignment;
import javafx.geometry.Insets;
import javafx.scene.control.OverrunStyle;

import java.util.ArrayList;
import java.util.List;

import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.DonutChartConstants.FULL_CIRCLE;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.DonutChartConstants.GAP_ANGLE;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.DonutChartConstants.CENTRE_CHAR_WIDTH;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.DonutChartConstants.CENTRE_MAX_FONT;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.DonutChartConstants.CENTRE_MIN_FONT;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.DonutChartConstants.LEGEND_MIN_WIDTH;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.DonutChartConstants.LEGEND_ROW_GAP;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.DonutChartConstants.NAME_MIN_WIDTH;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.DonutChartConstants.MIN_ANGLE;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.DonutChartConstants.NAME_MAX_WIDTH;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.DonutChartConstants.POP;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.DonutChartConstants.SIDE;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.DonutChartConstants.START_ANGLE;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.DonutChartConstants.THICKNESS;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.L;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/**
 * A ring with one slice per item and a legend beside it that names each slice with its share. The centre shows the
 * total; pointing at a slice (or at its legend row, or reaching it with the arrow keys) moves the slice out a little,
 * softens the others and shows that slice's name and share in the centre. A slice smaller than a few degrees is drawn
 * a little larger so it can still be seen and pointed at.
 *
 * <p>With no slices it says so ({@link #setEmptyText}). From the keyboard the chart is one stop: Left/Up and Right/Down
 * move from slice to slice, Home and End go to the first and last, and the slice reached is read out.
 */
public final class DonutChart extends GridPane {

    private final Pane ring = new Pane();
    private final Label total = new Label();
    private final Label caption = new Label();
    private final VBox legend = new VBox(LEGEND_ROW_GAP);
    private final Label empty = new Label(KitTexts.get(KitText.NO_DATA));
    private final FocusTooltip focusTip = new FocusTooltip();
    private final List<Group> groups = new ArrayList<>();
    private final List<Arc> arcs = new ArrayList<>();
    private final List<HBox> rows = new ArrayList<>();
    private List<DonutSlice> slices = List.of();
    private String totalText = "";
    private String captionText = "";
    private int emphasized = -1;
    private int reached = -1;
    private boolean reading;

    @Override
    protected double computeMinWidth(double height) {
        return SIDE;
    }

    public DonutChart() {
        // The legend sits beside the ring, or under it when the width does not fit both.
        setHgap(L);
        setVgap(L);
        setAlignment(Pos.CENTER_LEFT);
        ring.setMinSize(SIDE, SIDE);
        ring.setPrefSize(SIDE, SIDE);
        ring.setMaxSize(SIDE, SIDE);
        total.getStyleClass().add("uk-donut-total");
        caption.getStyleClass().addAll("uk-muted", "uk-donut-caption");
        for (Label label : List.of(total, caption)) {
            label.setTextAlignment(TextAlignment.CENTER);
            label.setAlignment(Pos.CENTER);
            label.setMaxWidth(SIDE - 2 * THICKNESS - 12);
            label.setTextOverrun(OverrunStyle.ELLIPSIS);
        }
        VBox centre = new VBox(2, total, caption);
        centre.setAlignment(Pos.CENTER);
        centre.setMouseTransparent(true);
        empty.getStyleClass().add("uk-muted");
        empty.setMouseTransparent(true);
        StackPane face = new StackPane(ring, centre, empty);
        face.setMinSize(SIDE, SIDE);
        face.setMaxSize(SIDE, SIDE);
        legend.setAlignment(Pos.CENTER_LEFT);
        legend.setMaxWidth(Double.MAX_VALUE);
        GridPane.setHgrow(legend, Priority.ALWAYS);
        add(face, 0, 0);
        add(legend, 1, 0);
        widthProperty().addListener((_, _, width) -> {
            boolean under = width.doubleValue() < SIDE + L + LEGEND_MIN_WIDTH;
            GridPane.setConstraints(legend, under ? 0 : 1, under ? 1 : 0);
            legend.setMinWidth(under ? 0 : LEGEND_MIN_WIDTH);
        });
        setFocusTraversable(true);
        getStyleClass().add("uk-chart-host");
        setPadding(new Insets(2));
        addEventHandler(KeyEvent.KEY_PRESSED, this::keyPressed);
        focusedProperty().addListener((_, _, focused) -> {
            if (Boolean.FALSE.equals(focused)) {
                reading = false;
                focusTip.hide();
                emphasize(-1);
            }
        });
        ring.setOnMouseExited(_ -> emphasize(-1));
    }

    /** What the chart says when it has no slices. */
    public void setEmptyText(String text) {
        empty.setText(text);
    }

    /**
     * Replaces the slices. {@code totalText} is what the centre shows at rest and {@code captionText} the line under it.
     */
    public void setSlices(List<DonutSlice> newSlices, String totalText, String captionText) {
        focusTip.hide();
        slices = newSlices.stream().filter(slice -> slice.value() > 0).toList();
        this.totalText = totalText;
        this.captionText = captionText;
        emphasized = -1;
        reached = -1;
        ring.getChildren().clear();
        groups.clear();
        arcs.clear();
        rows.clear();
        legend.getChildren().clear();
        empty.setVisible(slices.isEmpty());
        double sum = slices.stream().mapToDouble(DonutSlice::value).sum();
        double[] angles = angles(sum);
        double start = START_ANGLE;
        for (int index = 0; index < slices.size(); index++) {
            DonutSlice slice = slices.get(index);
            double length = -angles[index];
            boolean gap = angles[index] > 2 * GAP_ANGLE + MIN_ANGLE / 2;
            Arc arc = new Arc(SIDE / 2, SIDE / 2, SIDE / 2 - THICKNESS / 2 - POP, SIDE / 2 - THICKNESS / 2 - POP,
                    gap ? start - GAP_ANGLE / 2 : start, gap ? length + GAP_ANGLE : length);
            arc.setType(ArcType.OPEN);
            arc.setStrokeWidth(THICKNESS);
            arc.getStyleClass().addAll("uk-donut-arc");
            arc.getStyleClass().addAll(slice.styleClasses());
            arc.setOpacity(slice.opacity());
            int position = index;
            Group group = new Group(arc);
            group.setOnMouseEntered(_ -> emphasize(position));
            QuickTooltip.install(group, slice.tooltip());
            ring.getChildren().add(group);
            groups.add(group);
            arcs.add(arc);
            double middle = Math.toRadians(start + length / 2);
            group.setUserData(new double[] {Math.cos(middle), -Math.sin(middle)});
            start += length;
            legend.getChildren().add(legendRow(index, slice));
        }
        showCentre(-1);
    }

    /** Each slice's angle in degrees; the small ones are raised to the minimum and the rest give way for it. */
    private double[] angles(double sum) {
        double[] result = new double[slices.size()];
        boolean[] small = new boolean[result.length];
        double raised = 0;
        double bigTotal = 0;
        for (int index = 0; index < result.length; index++) {
            result[index] = FULL_CIRCLE * slices.get(index).value() / sum;
            small[index] = result[index] < MIN_ANGLE;
            if (small[index]) {
                result[index] = MIN_ANGLE;
                raised += MIN_ANGLE;
            } else {
                bigTotal += result[index];
            }
        }
        double scale = bigTotal <= 0 ? 1 : (FULL_CIRCLE - raised) / bigTotal;
        for (int index = 0; index < result.length; index++) {
            if (!small[index]) {
                result[index] *= scale;
            }
        }
        return result;
    }

    private HBox legendRow(int index, DonutSlice slice) {
        Region swatch = new Region();
        swatch.getStyleClass().addAll("uk-swatch");
        swatch.getStyleClass().addAll(slice.styleClasses());
        swatch.setOpacity(slice.opacity());
        swatch.setMinSize(12, 12);
        swatch.setPrefSize(12, 12);
        swatch.setMaxSize(12, 12);
        Label name = new Label(slice.label());
        name.getStyleClass().addAll("uk-muted", "uk-text-label");
        name.setMaxWidth(NAME_MAX_WIDTH);
        name.setMinWidth(NAME_MIN_WIDTH);
        HBox.setHgrow(name, Priority.ALWAYS);
        name.setTextOverrun(OverrunStyle.ELLIPSIS);
        Label share = new Label(slice.share());
        share.getStyleClass().add("uk-text-label");
        share.setMinWidth(Region.USE_PREF_SIZE);
        HBox row = new HBox(S, swatch, name, share);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("uk-ranked-row");
        row.setOnMouseEntered(_ -> emphasize(index));
        row.setOnMouseExited(_ -> emphasize(-1));
        QuickTooltip.install(row, slice.tooltip());
        row.setAccessibleText(slice.tooltip());
        rows.add(row);
        return row;
    }

    /** Moves one slice out and softens the others; -1 puts every slice back. */
    private void emphasize(int index) {
        if (index == emphasized) {
            return;
        }
        emphasized = index;
        for (int position = 0; position < groups.size(); position++) {
            Group group = groups.get(position);
            double[] direction = (double[]) group.getUserData();
            boolean out = position == index;
            group.setTranslateX(out ? direction[0] * POP : 0);
            group.setTranslateY(out ? direction[1] * POP : 0);
            arcs.get(position).getStyleClass().remove("uk-dim");
            if (index >= 0 && !out) {
                arcs.get(position).getStyleClass().add("uk-dim");
            }
        }
        showCentre(index);
    }

    private void showCentre(int index) {
        if (index < 0) {
            total.setText(totalText);
            caption.setText(captionText);
        } else {
            total.setText(slices.get(index).share());
            caption.setText(slices.get(index).label());
        }
        // A long total gets a smaller type instead of being cut: the hole of the ring is only so wide.
        double room = SIDE - 2 * THICKNESS - 2 * POP;
        double size = Math.max(CENTRE_MIN_FONT, Math.min(CENTRE_MAX_FONT,
                room / (Math.max(1, total.getText().length()) * CENTRE_CHAR_WIDTH)));
        total.setStyle("-fx-font-size: " + Math.floor(size) + "px;");
    }

    private void keyPressed(KeyEvent event) {
        if (slices.isEmpty()) {
            return;
        }
        if (!reading && event.getCode().isArrowKey()) {
            reading = true;
            reach(Math.max(reached, 0));
            event.consume();
            return;
        }
        switch (event.getCode()) {
            case LEFT, UP -> reach(Math.floorMod(reached - 1, slices.size()));
            case RIGHT, DOWN -> reach(Math.floorMod(reached + 1, slices.size()));
            case HOME -> reach(0);
            case END -> reach(slices.size() - 1);
            case ESCAPE -> {
                focusTip.hide();
                return;
            }
            default -> {
                return;
            }
        }
        event.consume();
    }

    private void reach(int index) {
        reached = index;
        emphasize(index);
        String text = slices.get(index).tooltip();
        setAccessibleText(text);
        focusTip.show(groups.get(index), text);
    }
}
