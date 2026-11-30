package io.github.gerarc.arqueo.uikit.component.organism.model;

/** One thing the palette can do: the group it is listed under, its name and what it does. */
public record Command(String group, String title, Runnable action) {
}
