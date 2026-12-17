package io.github.gerarc.arqueo.uikit.component.organism.model;

/**
 * The widths a table column can take, as CSS tables define them: the narrowest it can be without cutting a word, the
 * width that fits most of its rows, and the width of its longest row.
 *
 * @param min     the narrowest width (figures never go below their widest row)
 * @param target  the width that fits most rows (a high percentile; for figures, the widest row)
 * @param max     the width of the longest row, up to a cap
 * @param figures whether the column holds figures (amounts, codes), which are never cut
 * @param wraps   whether rows longer than the target wrap onto another line
 */
public record ColumnFit(double min, double target, double max, boolean figures, boolean wraps) {
}
