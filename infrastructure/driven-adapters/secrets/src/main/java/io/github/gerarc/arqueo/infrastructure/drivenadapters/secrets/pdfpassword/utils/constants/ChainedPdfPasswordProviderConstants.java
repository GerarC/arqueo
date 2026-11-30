package io.github.gerarc.arqueo.infrastructure.drivenadapters.secrets.pdfpassword.utils.constants;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.secrets.pdfpassword.adapter.ChainedPdfPasswordProvider;

/** Constants of {@link ChainedPdfPasswordProvider}. */
public final class ChainedPdfPasswordProviderConstants {

    private ChainedPdfPasswordProviderConstants() {
    }

    /** Name of the environment variable holding a PDF password. */
    public static final String ENVIRONMENT_VARIABLE = "FINANCIAL_PDF_PASSWORD";
}
