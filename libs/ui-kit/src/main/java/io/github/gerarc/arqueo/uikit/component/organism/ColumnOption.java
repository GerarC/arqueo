package io.github.gerarc.arqueo.uikit.component.organism;

/** Presentation options of a {@link DataTable} column. */
public enum ColumnOption {
    /** Right-aligned cells (numbers). */
    RIGHT,
    /** Centred cells. */
    CENTER,
    /** The user cannot sort by this column. */
    UNSORTABLE,
    /** Long text wraps instead of being cut. */
    WRAP
}
