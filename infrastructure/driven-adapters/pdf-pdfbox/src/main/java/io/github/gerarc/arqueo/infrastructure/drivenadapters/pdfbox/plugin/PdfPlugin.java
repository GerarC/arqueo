package io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.plugin;

import io.github.gerarc.arqueo.domain.extraction.spi.PdfTextExtractor;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentFileSource;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.extraction.adapter.PdfBoxTextExtractor;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.source.adapter.PdfFileSourceAdapter;
import io.github.gerarc.arqueo.kernelapi.plugin.api.PluginContext;
import io.github.gerarc.arqueo.kernelapi.plugin.model.PluginDescriptor;
import io.github.gerarc.arqueo.kernelapi.plugin.spi.Plugin;

/** System plugin "pdf": opens PDF files and extracts their text with coordinates. */
public final class PdfPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("pdf", "1", "PDF reading (PDFBox)");
    }

    @Override
    public void start(PluginContext context) {
        context.provide(DocumentFileSource.class, new PdfFileSourceAdapter());
        context.provide(PdfTextExtractor.class, new PdfBoxTextExtractor());
    }
}
