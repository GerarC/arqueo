package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.constants;

import java.math.BigDecimal;

/** Constants of MoneyFormat. */
public final class MoneyFormatConstants {

    public static final BigDecimal MILLION = BigDecimal.valueOf(1_000_000);
    /** From here on a headline amount drops its cents. */
    public static final BigDecimal WITHOUT_CENTS = BigDecimal.valueOf(10_000);

    private MoneyFormatConstants() {
    }
}
