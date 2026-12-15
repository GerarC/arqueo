package io.github.gerarc.arqueo.uikit.component.organism;

import io.github.gerarc.arqueo.uikit.component.organism.model.SankeyLinkSpec;
import io.github.gerarc.arqueo.uikit.component.organism.model.SankeyNodeSpec;
import io.github.gerarc.arqueo.uikit.util.tooltip.QuickTooltip;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.shape.ClosePath;
import javafx.scene.shape.CubicCurveTo;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.scene.shape.Rectangle;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.SankeyChartConstants.COLORS;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.SankeyChartConstants.DEFAULT_HEIGHT;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.SankeyChartConstants.LABEL_MARGIN;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.SankeyChartConstants.LABEL_PADDING;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.SankeyChartConstants.MIN_BAND;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.SankeyChartConstants.NODE_GAP;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.SankeyChartConstants.NODE_WIDTH;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.SankeyChartConstants.TOP_MARGIN;

/**
 * A three-column Sankey diagram: nodes are stacked bars, bands between them are as thick as the value they carry.
 * It is drawn with plain shapes (no chart library); colours come from the theme's chart colours through style
 * classes, so every theme works. The shapes are rebuilt only when the data or the size changes.
 */
public final class SankeyChart extends Pane {

    private List<SankeyNodeSpec> nodes = List.of();
    private List<SankeyLinkSpec> links = List.of();

    public SankeyChart() {
        getStyleClass().add("uk-sankey");
        setPrefHeight(DEFAULT_HEIGHT);
        setMinHeight(DEFAULT_HEIGHT / 2);
        widthProperty().addListener((observable, previous, current) -> rebuild());
        heightProperty().addListener((observable, previous, current) -> rebuild());
    }

    /** Replaces the data and redraws. Every link must refer to nodes of the given list. */
    public void setData(List<SankeyNodeSpec> newNodes, List<SankeyLinkSpec> newLinks) {
        this.nodes = List.copyOf(newNodes);
        this.links = List.copyOf(newLinks);
        rebuild();
    }

    private void rebuild() {
        getChildren().clear();
        double width = getWidth();
        double height = getHeight();
        if (nodes.isEmpty() || width <= 2 * LABEL_MARGIN || height <= 0) {
            return;
        }
        Map<String, double[]> boxes = placeNodes(width, height);
        List<javafx.scene.Node> bands = new ArrayList<>();
        List<javafx.scene.Node> bars = new ArrayList<>();
        Map<String, Double> outOffset = new HashMap<>();
        Map<String, Double> inOffset = new HashMap<>();
        double scale = scale(height);
        for (SankeyLinkSpec link : links) {
            double[] from = boxes.get(link.sourceKey());
            double[] to = boxes.get(link.targetKey());
            if (from == null || to == null) {
                continue;
            }
            double thickness = Math.max(MIN_BAND, link.value() * scale);
            double y0 = from[1] + outOffset.merge(link.sourceKey(), 0.0, Double::sum);
            double y1 = to[1] + inOffset.merge(link.targetKey(), 0.0, Double::sum);
            outOffset.merge(link.sourceKey(), thickness, Double::sum);
            inOffset.merge(link.targetKey(), thickness, Double::sum);
            bands.add(band(from[0] + NODE_WIDTH, y0, to[0], y1, thickness, link));
        }
        for (SankeyNodeSpec node : nodes) {
            double[] box = boxes.get(node.key());
            Rectangle bar = new Rectangle(box[0], box[1], NODE_WIDTH, Math.max(MIN_BAND, box[2]));
            bar.getStyleClass().addAll("uk-sankey-node", "uk-sankey-node-" + color(node.colorIndex()));
            QuickTooltip.install(bar, node.tooltip());
            bars.add(bar);
            bars.add(label(node, box));
        }
        getChildren().addAll(bands);
        getChildren().addAll(bars);
    }

    /** x, y and height of every node: the columns spread over the width, each one centred vertically. */
    private Map<String, double[]> placeNodes(double width, double height) {
        double scale = scale(height);
        double usable = width - 2 * LABEL_MARGIN - NODE_WIDTH;
        Map<String, double[]> boxes = new HashMap<>();
        for (int column = 0; column <= 2; column++) {
            List<SankeyNodeSpec> inColumn = new ArrayList<>();
            for (SankeyNodeSpec node : nodes) {
                if (node.column() == column) {
                    inColumn.add(node);
                }
            }
            double total = inColumn.stream().mapToDouble(node -> Math.max(MIN_BAND, node.value() * scale)).sum()
                    + NODE_GAP * Math.max(0, inColumn.size() - 1);
            double y = TOP_MARGIN + Math.max(0, (height - TOP_MARGIN - total) / 2);
            double x = LABEL_MARGIN + usable * column / 2;
            for (SankeyNodeSpec node : inColumn) {
                double size = Math.max(MIN_BAND, node.value() * scale);
                boxes.put(node.key(), new double[] {x, y, size});
                y += size + NODE_GAP;
            }
        }
        return boxes;
    }

    /** One scale for the three columns, so a band keeps its thickness from one end to the other. */
    private double scale(double height) {
        double scale = Double.MAX_VALUE;
        for (int column = 0; column <= 2; column++) {
            double sum = 0;
            int count = 0;
            for (SankeyNodeSpec node : nodes) {
                if (node.column() == column) {
                    sum += node.value();
                    count++;
                }
            }
            if (sum > 0) {
                scale = Math.min(scale, (height - TOP_MARGIN - NODE_GAP * Math.max(0, count - 1)) / sum);
            }
        }
        return scale == Double.MAX_VALUE || scale < 0 ? 0 : scale;
    }

    private Path band(double x0, double y0, double x1, double y1, double thickness, SankeyLinkSpec link) {
        double middle = (x0 + x1) / 2;
        Path path = new Path(new MoveTo(x0, y0),
                new CubicCurveTo(middle, y0, middle, y1, x1, y1),
                new LineTo(x1, y1 + thickness),
                new CubicCurveTo(middle, y1 + thickness, middle, y0 + thickness, x0, y0 + thickness),
                new ClosePath());
        path.getStyleClass().addAll("uk-sankey-link", "uk-sankey-link-" + color(link.colorIndex()));
        QuickTooltip.install(path, link.tooltip());
        return path;
    }

    /** The label sits outside the node: left of the first column, right of the last, above the middle one. */
    private Label label(SankeyNodeSpec node, double[] box) {
        Label label = new Label(node.label());
        label.getStyleClass().add("uk-sankey-label");
        label.setMaxWidth(LABEL_MARGIN - 2 * LABEL_PADDING);
        label.setMouseTransparent(true);
        double midY = box[1] + box[2] / 2 - 9;
        switch (node.column()) {
            case 0 -> {
                label.setLayoutX(box[0] - LABEL_PADDING - label.getMaxWidth());
                label.setPrefWidth(label.getMaxWidth());
                label.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
                label.setLayoutY(midY);
            }
            case 1 -> {
                label.setLayoutX(box[0] - label.getMaxWidth() / 2 + NODE_WIDTH / 2);
                label.setPrefWidth(label.getMaxWidth());
                label.setAlignment(javafx.geometry.Pos.CENTER);
                label.setLayoutY(Math.max(0, box[1] - 24));
            }
            default -> {
                label.setLayoutX(box[0] + NODE_WIDTH + LABEL_PADDING);
                label.setLayoutY(midY);
            }
        }
        return label;
    }

    private static int color(int index) {
        return Math.floorMod(index, COLORS) + 1;
    }
}
