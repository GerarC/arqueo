package io.github.gerarc.arqueo.application.certificate.utils.constants;

import io.github.gerarc.arqueo.application.certificate.usecase.ImportIncomeCertificateUseCase;

import java.util.Currency;

/** Constants of {@link ImportIncomeCertificateUseCase}. */
public final class ImportIncomeCertificateUseCaseConstants {

    private ImportIncomeCertificateUseCaseConstants() {
    }

    public static final Currency COP = Currency.getInstance("COP");

    public static final int TAG_LENGTH = 8;
}
