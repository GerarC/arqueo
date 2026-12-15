package io.github.gerarc.arqueo.uikit.component.organism.model;

/**
 * A band between two nodes of a {@link io.github.gerarc.arqueo.uikit.component.organism.SankeyChart}.
 *
 * @param sourceKey  key of the node it leaves
 * @param targetKey  key of the node it enters
 * @param value      the size of the band (positive)
 * @param colorIndex which chart colour tints it
 * @param tooltip    the text shown over the band
 */
public record SankeyLinkSpec(String sourceKey, String targetKey, double value, int colorIndex, String tooltip) {
}
