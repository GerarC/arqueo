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
    /** Long text wraps instead of being cut. */
    WRAP,
    /** The cells use the monospaced font (amounts, codes); it only affects how the column width is measured. */
    MONO
}
