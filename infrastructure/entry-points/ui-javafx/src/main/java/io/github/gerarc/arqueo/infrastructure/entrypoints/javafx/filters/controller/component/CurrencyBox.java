package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.controller.component;

import javafx.scene.control.ComboBox;
import javafx.scene.control.Tooltip;
import javafx.util.StringConverter;

import java.util.Currency;

/** A box of currencies that shows their ISO codes. */
public final class CurrencyBox extends ComboBox<Currency> {

    public CurrencyBox(String tooltip) {
        setConverter(new StringConverter<>() {
            @Override
            public String toString(Currency value) {
                return value == null ? "" : value.getCurrencyCode();
            }

            @Override
            public Currency fromString(String text) {
                return null;
            }
        });
        setTooltip(new Tooltip(tooltip));
        setMaxWidth(Double.MAX_VALUE);
    }
}
