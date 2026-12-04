package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.component;

import io.github.gerarc.arqueo.uikit.component.atom.AmountLabel;
import java.math.BigDecimal;
import java.util.function.Function;
import javafx.scene.control.Label;

/** The big figure of a KPI card, styled the same way in every view. */
public final class KpiValue {
    private static final String STYLE = "arqueo-kpi-value";

    private KpiValue() {
    }

    public static Label text(String text) {
        Label label = new Label(text);
        label.getStyleClass().add(STYLE);
        return label;
    }

    public static AmountLabel amount(BigDecimal value, Function<BigDecimal, String> format) {
        AmountLabel label = new AmountLabel(value, format);
        label.getStyleClass().add(STYLE);
        return label;
    }
}
