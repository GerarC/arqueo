package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.utils;

import java.math.BigDecimal;

/** Reads the numbers the user types in the tax window. */
public final class TaxNumbers {

    private TaxNumbers() {
    }

    /** Accepts 1234.5, 1234,5 and thousands separators written as spaces. */
    public static BigDecimal parse(String text) {
        return new BigDecimal(text.strip().replace(" ", "").replace(',', '.'));
    }
}
