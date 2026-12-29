package io.github.gerarc.arqueo.uikit.component.organism.model;

import io.github.gerarc.arqueo.uikit.component.organism.DataTable;

import java.util.function.Function;

/**
 * How a {@link DataTable} measures a column to give it a width that fits its content: the text a row shows in that
 * column and whether the column uses the monospaced amount font.
 *
 * @param text        the text of the row in that column
 * @param monospaced  whether the cells use the monospaced font (amounts, codes)
 * @param singleLine  whether the text must never wrap onto a second line
 * @param primary     whether the column keeps a readable width while the others shrink
 */
public record ColumnSample<T>(Function<T, String> text, boolean monospaced, boolean singleLine,
        boolean primary) {
}
