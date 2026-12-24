package io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.plugin;

import io.github.gerarc.arqueo.domain.extraction.spi.PdfTextExtractor;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentFileSource;
import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.extraction.adapter.PdfBoxTextExtractor;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.source.adapter.PdfFileSourceAdapter;

/** System plugin "pdf": opens PDF files and extracts their text with coordinates. */
public final class PdfPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("pdf", "1", "PDF reading (PDFBox)");
    }

    @Override
    public void configure(Registry registry) {
        registry.provide(DocumentFileSource.class)
                .with(PdfFileSourceAdapter.class);
        registry.provide(PdfTextExtractor.class)
                .with(PdfBoxTextExtractor.class);
    }
}
