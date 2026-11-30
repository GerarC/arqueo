package io.github.gerarc.arqueo.application.tax.utils.constants;

import io.github.gerarc.arqueo.application.tax.usecase.SetTrmUseCase;

import java.util.Currency;

/** Constants of {@link SetTrmUseCase}. */
public final class SetTrmUseCaseConstants {

    private SetTrmUseCaseConstants() {
    }

    public static final Currency COP = Currency.getInstance("COP");
}
