package io.github.gerarc.arqueo.application.certificate.utils.constants;

import io.github.gerarc.arqueo.application.certificate.usecase.GetPayrollCrossChecksUseCase;

import java.util.Currency;

/** Constants of {@link GetPayrollCrossChecksUseCase}. */
public final class GetPayrollCrossChecksUseCaseConstants {

    private GetPayrollCrossChecksUseCaseConstants() {
    }

    public static final Currency COP = Currency.getInstance("COP");
}
