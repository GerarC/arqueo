package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.certificate.plugin;

import io.github.gerarc.arqueo.domain.certificate.spi.IncomeCertificateParser;
import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.certificate.parser.Form220Parser;

/** System plugin "parsers-certificate": reads the income and withholding certificate (Form 220). */
public final class CertificateParsersPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("parsers-certificate", "1", "Income certificate parser");
    }

    @Override
    public void configure(Registry registry) {
        registry.provide(IncomeCertificateParser.class)
                .with(Form220Parser.class);
    }
}
