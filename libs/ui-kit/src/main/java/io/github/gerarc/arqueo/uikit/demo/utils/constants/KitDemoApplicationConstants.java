package io.github.gerarc.arqueo.uikit.demo.utils.constants;

import io.github.gerarc.arqueo.uikit.demo.KitDemoApplication;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.function.Function;

/** Constants of {@link KitDemoApplication}. */
public final class KitDemoApplicationConstants {

    private KitDemoApplicationConstants() {
    }

    public static final long CHECK_TIMEOUT_SECONDS = 20;

    public static final DateTimeFormatter DATE = DateTimeFormatter.ISO_LOCAL_DATE;

    public static final Function<BigDecimal, String> MONEY = value -> String.format("$ %,.2f", value);
}
