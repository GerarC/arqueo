package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.demo.utils.constants;

import io.github.gerarc.arqueo.domain.account.model.Institution;

import java.util.Currency;

/** Constants of {@link DemoDataSeeder}. */
public final class DemoDataSeederConstants {

    private DemoDataSeederConstants() {
    }

    public static final long SEED = 20260101L;

    public static final Currency COP = Currency.getInstance("COP");

    public static final Institution BANCOLOMBIA = new Institution("bancolombia");

    public static final Institution NU = new Institution("nu");

    public static final int ROWS_PER_PAGE = 35;

    public static final int FIRST_ROW_LINE = 8;
}
