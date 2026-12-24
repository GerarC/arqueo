package io.github.gerarc.arqueo.application.certificate.plugin;

import io.github.gerarc.arqueo.application.certificate.service.impl.DefaultCertificateReader;
import io.github.gerarc.arqueo.application.certificate.service.impl.DefaultCertificateTaxEntries;
import io.github.gerarc.arqueo.application.certificate.usecase.GetPayrollCrossChecksUseCase;
import io.github.gerarc.arqueo.application.certificate.usecase.ImportIncomeCertificateUseCase;
import io.github.gerarc.arqueo.domain.analytics.spi.AnalyticsQueryPort;
import io.github.gerarc.arqueo.domain.certificate.api.GetPayrollCrossChecksServicePort;
import io.github.gerarc.arqueo.domain.certificate.api.ImportIncomeCertificateServicePort;
import io.github.gerarc.arqueo.domain.certificate.spi.IncomeCertificateCommandPort;
import io.github.gerarc.arqueo.domain.certificate.spi.IncomeCertificateParser;
import io.github.gerarc.arqueo.domain.certificate.spi.IncomeCertificateQueryPort;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfTextExtractor;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.domain.taxentry.spi.TaxEntryCommandPort;
import io.github.gerarc.arqueo.domain.taxentry.spi.TaxEntryQueryPort;
import io.github.gerarc.arqueo.domain.shared.api.PluginContext;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

/** System plugin "certificate": builds the use cases of the feature and offers them as services. */
public final class CertificatePlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("certificate", "1", "Certificate").requiring("parsers-certificate", "pdf", "persistence");
    }

    @Override
    public void start(PluginContext context) {
        PdfTextExtractor pdfTextExtractor = context.service(PdfTextExtractor.class);
        IncomeCertificateParser incomeCertificateParser = context.service(IncomeCertificateParser.class);
        TaxEntryQueryPort taxEntryQueryPort = context.service(TaxEntryQueryPort.class);
        TaxEntryCommandPort taxEntryCommandPort = context.service(TaxEntryCommandPort.class);
        IncomeCertificateCommandPort incomeCertificateCommandPort = context.service(IncomeCertificateCommandPort.class);
        ClockPort clockPort = context.service(ClockPort.class);
        ImportIncomeCertificateServicePort importIncomeCertificateServicePort = new ImportIncomeCertificateUseCase(
                new DefaultCertificateReader(pdfTextExtractor, incomeCertificateParser),
                new DefaultCertificateTaxEntries(taxEntryQueryPort, taxEntryCommandPort), incomeCertificateCommandPort,
                clockPort);
        context.provide(ImportIncomeCertificateServicePort.class, importIncomeCertificateServicePort);
        IncomeCertificateQueryPort incomeCertificateQueryPort = context.service(IncomeCertificateQueryPort.class);
        AnalyticsQueryPort analyticsQueryPort = context.service(AnalyticsQueryPort.class);
        GetPayrollCrossChecksServicePort getPayrollCrossChecksServicePort = new GetPayrollCrossChecksUseCase(incomeCertificateQueryPort, analyticsQueryPort);
        context.provide(GetPayrollCrossChecksServicePort.class, getPayrollCrossChecksServicePort);
    }
}
