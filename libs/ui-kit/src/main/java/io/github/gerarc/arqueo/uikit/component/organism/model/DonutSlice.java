package io.github.gerarc.arqueo.uikit.component.organism.model;

import java.util.List;

/**
 * One slice of a donut: its name, the share the caller prints for it ("51.4 %"), the text of its tooltip and its size.
 * {@code styleClasses} colour it (the chart series classes) and {@code opacity} makes it a softer shade of that colour,
 * so slices of one kind can share a hue.
 */
public record DonutSlice(String label, String share, String tooltip, double value, List<String> styleClasses,
        double opacity) {

    public DonutSlice {
        styleClasses = List.copyOf(styleClasses);
    }

    public DonutSlice(String label, String share, String tooltip, double value, List<String> styleClasses) {
        this(label, share, tooltip, value, styleClasses, 1);
    }
}
