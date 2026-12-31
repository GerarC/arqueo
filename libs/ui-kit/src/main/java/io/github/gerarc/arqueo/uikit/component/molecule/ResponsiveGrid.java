package io.github.gerarc.arqueo.uikit.component.molecule;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.layout.Pane;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ResponsiveGridConstants.DEFAULT_GAP;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ResponsiveGridConstants.DEFAULT_MIN_COLUMN_WIDTH;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ResponsiveGridConstants.STYLE_CLASS;

/**
 * Lays its children out in as many equal columns as fit: every column is at least {@code minColumnWidth} wide and
 * the columns share the available width, so cards grow when there is room and wrap into fewer columns when there is
 * not. Children of a row are stretched to the height of the tallest one.
 *
 * <p>Meant for cards or tiles of similar content. It reports a preferred width of one column, so a parent such as a
 * {@code ScrollPane} with {@code fitToWidth} gives it the real width and it never forces a horizontal scroll bar.
 */
public final class ResponsiveGrid extends Pane {

    private final DoubleProperty minColumnWidth = new SimpleDoubleProperty(this, "minColumnWidth", DEFAULT_MIN_COLUMN_WIDTH);
    private final DoubleProperty gap = new SimpleDoubleProperty(this, "gap", DEFAULT_GAP);
    private final IntegerProperty maxColumns = new SimpleIntegerProperty(this, "maxColumns", 0);

    public ResponsiveGrid() {
        getStyleClass().add(STYLE_CLASS);
        minColumnWidth.addListener(observable -> requestLayout());
        gap.addListener(observable -> requestLayout());
        maxColumns.addListener(observable -> requestLayout());
    }

    public ResponsiveGrid(double minColumnWidth, double gap) {
        this();
        this.minColumnWidth.set(minColumnWidth);
        this.gap.set(gap);
    }

    /** Smallest width a column may have, in pixels. */
    public DoubleProperty minColumnWidthProperty() {
        return minColumnWidth;
    }

    /** Space between columns and between rows, in pixels. */
    public DoubleProperty gapProperty() {
        return gap;
    }

    /** Upper limit of columns; 0 means no limit. */
    public IntegerProperty maxColumnsProperty() {
        return maxColumns;
    }

    @Override
    public Orientation getContentBias() {
        return Orientation.HORIZONTAL;
    }

    @Override
    protected double computeMinWidth(double height) {
        Insets insets = getInsets();
        // The minimum column width decides the number of columns, never the width of the window.
        return insets.getLeft() + insets.getRight();
    }

    @Override
    protected double computePrefWidth(double height) {
        Insets insets = getInsets();
        return insets.getLeft() + minColumnWidth.get() + insets.getRight();
    }

    @Override
    protected double computePrefHeight(double width) {
        Insets insets = getInsets();
        double usable = (width < 0 ? minColumnWidth.get() : width - insets.getLeft() - insets.getRight());
        java.util.List<Node> children = managedChildren();
        int count = children.size();
        int columns = columnsFor(usable, count);
        double columnWidth = columnWidth(usable, columns);
        double total = 0;
        int rows = 0;
        for (int start = 0; start < count; start += columns) {
            total += rowHeight(children, start, Math.min(start + columns, count), columnWidth);
            rows++;
        }
        total += Math.max(rows - 1, 0) * gap.get();
        return insets.getTop() + total + insets.getBottom();
    }

    @Override
    protected void layoutChildren() {
        Insets insets = getInsets();
        double usable = getWidth() - insets.getLeft() - insets.getRight();
        java.util.List<Node> children = managedChildren();
        int count = children.size();
        int columns = columnsFor(usable, count);
        double columnWidth = columnWidth(usable, columns);
        double y = insets.getTop();
        for (int start = 0; start < count; start += columns) {
            int end = Math.min(start + columns, count);
            double height = rowHeight(children, start, end, columnWidth);
            for (int i = start; i < end; i++) {
                double x = insets.getLeft() + (i - start) * (columnWidth + gap.get());
                children.get(i).resizeRelocate(x, y, columnWidth, height);
            }
            y += height + gap.get();
        }
    }

    private int columnsFor(double usableWidth, int count) {
        int fits = (int) Math.floor((usableWidth + gap.get()) / (minColumnWidth.get() + gap.get()));
        int limit = maxColumns.get() > 0 ? maxColumns.get() : Integer.MAX_VALUE;
        return Math.max(1, Math.min(Math.min(fits, limit), Math.max(count, 1)));
    }

    private double columnWidth(double usableWidth, int columns) {
        return Math.max(0, (usableWidth - (columns - 1) * gap.get()) / columns);
    }

    private double rowHeight(java.util.List<Node> children, int start, int end, double columnWidth) {
        double height = 0;
        for (int i = start; i < end; i++) {
            height = Math.max(height, children.get(i).prefHeight(columnWidth));
        }
        return height;
    }

    private java.util.List<Node> managedChildren() {
        return getChildren().stream().filter(Node::isManaged).toList();
    }
}
