package io.github.gerarc.arqueo.application.certificate.plugin;

import io.github.gerarc.arqueo.application.certificate.service.CertificateReader;
import io.github.gerarc.arqueo.application.certificate.service.CertificateTaxEntries;
import io.github.gerarc.arqueo.application.certificate.service.impl.DefaultCertificateReader;
import io.github.gerarc.arqueo.application.certificate.service.impl.DefaultCertificateTaxEntries;
import io.github.gerarc.arqueo.application.certificate.usecase.GetPayrollCrossChecksUseCase;
import io.github.gerarc.arqueo.application.certificate.usecase.ImportIncomeCertificateUseCase;
import io.github.gerarc.arqueo.domain.certificate.api.GetPayrollCrossChecksServicePort;
import io.github.gerarc.arqueo.domain.certificate.api.ImportIncomeCertificateServicePort;
import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

/** System plugin "certificate": builds the use cases of the feature and offers them as services. */
public final class CertificatePlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("certificate", "1", "Certificate");
    }

    @Override
    public void configure(Registry registry) {
        registry.bind(CertificateReader.class)
                .with(DefaultCertificateReader.class);
        registry.bind(CertificateTaxEntries.class)
                .with(DefaultCertificateTaxEntries.class);
        registry.provide(ImportIncomeCertificateServicePort.class)
                .with(ImportIncomeCertificateUseCase.class);
        registry.provide(GetPayrollCrossChecksServicePort.class)
                .with(GetPayrollCrossChecksUseCase.class);
    }
}
