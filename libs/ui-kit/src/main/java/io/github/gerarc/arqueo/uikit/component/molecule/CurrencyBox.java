package io.github.gerarc.arqueo.uikit.component.molecule;

import io.github.gerarc.arqueo.uikit.util.tooltip.QuickTooltip;
import javafx.scene.control.ComboBox;
import javafx.util.StringConverter;

import java.util.Currency;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.CurrencyBoxConstants.STYLE_CLASS;

/** A box of currencies that shows their ISO codes. */
public final class CurrencyBox extends ComboBox<Currency> {

    public CurrencyBox(String tooltip) {
        getStyleClass().add(STYLE_CLASS);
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
        setTooltip(QuickTooltip.create(tooltip));
        setAccessibleText(tooltip);
        setMaxWidth(Double.MAX_VALUE);
    }
}
