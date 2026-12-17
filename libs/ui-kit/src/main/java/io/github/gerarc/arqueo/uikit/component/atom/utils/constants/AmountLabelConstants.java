package io.github.gerarc.arqueo.uikit.component.atom.utils.constants;

import io.github.gerarc.arqueo.uikit.component.atom.AmountLabel;

import java.util.List;

/** Constants of {@link AmountLabel}. */
public final class AmountLabelConstants {

    private AmountLabelConstants() {
    }

    public static final String STYLE_CLASS = "uk-amount";

    public static final String POSITIVE_CLASS = "uk-positive";

    public static final String NEGATIVE_CLASS = "uk-negative";

    public static final String ZERO_CLASS = "uk-zero";

    public static final List<String> SIGN_CLASSES = List.of(POSITIVE_CLASS, NEGATIVE_CLASS, ZERO_CLASS);
}
