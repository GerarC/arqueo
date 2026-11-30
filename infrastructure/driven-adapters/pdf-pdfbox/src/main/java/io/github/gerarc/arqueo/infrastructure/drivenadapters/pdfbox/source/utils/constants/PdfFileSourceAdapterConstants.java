package io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.source.utils.constants;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.source.adapter.PdfFileSourceAdapter;

import java.nio.charset.StandardCharsets;

/** Constants of {@link PdfFileSourceAdapter}. */
public final class PdfFileSourceAdapterConstants {

    private PdfFileSourceAdapterConstants() {
    }

    public static final byte[] PDF_MAGIC = "%PDF-".getBytes(StandardCharsets.US_ASCII);
}
