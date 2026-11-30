package io.github.gerarc.arqueo.uikit.component.organism.model;

/** What happens when a bar is clicked. */
@FunctionalInterface
public interface BarClickHandler {
    void clicked(String seriesName, String category);
}
