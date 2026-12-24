package io.github.gerarc.arqueo.application.tax.utils.constants;

import io.github.gerarc.arqueo.application.tax.usecase.GetTaxReportUseCase;

import java.util.List;

/** Constants of {@link GetTaxReportUseCase}. */
public final class GetTaxReportUseCaseConstants {

    private GetTaxReportUseCaseConstants() {
    }

    /** Codes of the documents to gather before filing; the UI translates them. */
    public static final List<String> CHECKLIST = List.of("rut", "signature", "exogena", "form220", "bankCertificates",
            "cardStatements", "mortgage", "health", "voluntaryContributions", "dependents", "icetex", "donations",
            "property", "debts", "form160");
}
