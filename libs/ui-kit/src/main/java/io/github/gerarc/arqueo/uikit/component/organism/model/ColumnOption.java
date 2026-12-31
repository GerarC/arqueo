package io.github.gerarc.arqueo.uikit.component.organism.model;

import io.github.gerarc.arqueo.uikit.component.organism.DataTable;

/** Presentation options of a {@link DataTable} column. */
public enum ColumnOption {
    /** Right-aligned cells (numbers). */
    RIGHT,
    /** Centred cells. */
    CENTER,
    /** The user cannot sort by this column. */
    UNSORTABLE,
    /** Text wraps onto more lines instead of being cut, whatever its length. */
    WRAP,
    /** The text is never wrapped, even when the column is too narrow for some rows (dates, short labels). */
    SINGLE_LINE,
    /** The column the others give way to: it keeps a readable width when the table is narrow. */
    PRIMARY,
    /** The column is dropped while the table is narrow. */
    SECONDARY,
    /** The column is dropped only at phone widths, where the figures would be pushed out of view. */
    PHONE_HIDDEN,
    /** The cells use the monospaced font (amounts, codes); it only affects how the column width is measured. */
    MONO
}
