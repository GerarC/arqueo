package io.github.gerarc.arqueo.uikit.component.organism.model;

/**
 * A node of a {@link io.github.gerarc.arqueo.uikit.component.organism.SankeyChart}.
 *
 * @param key        unique name the links refer to
 * @param label      the text drawn beside the node
 * @param column     0 (left), 1 (middle) or 2 (right)
 * @param value      the size of the node (positive)
 * @param colorIndex which of the theme's chart colours fills it (any number; it wraps around)
 * @param tooltip    the text shown over the node
 */
public record SankeyNodeSpec(String key, String label, int column, double value, int colorIndex, String tooltip) {
}
