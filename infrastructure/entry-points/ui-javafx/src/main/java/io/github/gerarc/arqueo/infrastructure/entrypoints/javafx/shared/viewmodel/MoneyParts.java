package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel;

/**
 * A formatted amount split for display: the part up to the decimal separator and the fraction after it (empty when
 * the currency has no fraction). Figures show the fraction smaller and lighter than the whole part.
 *
 * @param whole    the text up to the decimal separator, with currency and sign as formatted
 * @param fraction the decimal separator and the decimals, or an empty text
 */
public record MoneyParts(String whole, String fraction) {
}
