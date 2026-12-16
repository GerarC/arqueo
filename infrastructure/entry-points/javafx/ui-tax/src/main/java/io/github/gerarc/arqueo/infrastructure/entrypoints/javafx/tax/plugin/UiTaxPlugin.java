package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.plugin;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.controller.TaxUiModule;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiExtensionPoints;
import io.github.gerarc.arqueo.domain.tax.api.GetTaxReportServicePort;
import io.github.gerarc.arqueo.domain.tax.api.SetTaxParameterServicePort;
import io.github.gerarc.arqueo.domain.tax.api.SetTaxBracketsServicePort;
import io.github.gerarc.arqueo.domain.tax.api.LoadSuggestedTaxBracketsServicePort;
import io.github.gerarc.arqueo.domain.tax.api.SetTrmServicePort;
import io.github.gerarc.arqueo.domain.certificate.api.ImportIncomeCertificateServicePort;
import io.github.gerarc.arqueo.domain.taxentry.api.AddTaxEntryServicePort;
import io.github.gerarc.arqueo.domain.taxentry.api.UpdateTaxEntryServicePort;
import io.github.gerarc.arqueo.domain.taxentry.api.RemoveTaxEntryServicePort;
import io.github.gerarc.arqueo.domain.export.api.ExportTableServicePort;
import io.github.gerarc.arqueo.domain.shared.model.StorageLocation;
import java.nio.file.Path;
import io.github.gerarc.arqueo.domain.shared.api.PluginContext;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

/** UI plugin "ui-tax": The tax working report window: an action other parts of the window can run. */
public final class UiTaxPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("ui-tax", "1", "Tax views").requiring("tax", "taxentry", "certificate", "export");
    }

    @Override
    public void start(PluginContext context) {
        GetTaxReportServicePort report = context.service(GetTaxReportServicePort.class);
        SetTaxParameterServicePort setParameter = context.service(SetTaxParameterServicePort.class);
        SetTaxBracketsServicePort setBrackets = context.service(SetTaxBracketsServicePort.class);
        LoadSuggestedTaxBracketsServicePort suggestedBrackets = context.service(LoadSuggestedTaxBracketsServicePort.class);
        SetTrmServicePort setTrm = context.service(SetTrmServicePort.class);
        ImportIncomeCertificateServicePort importCertificate = context.service(ImportIncomeCertificateServicePort.class);
        AddTaxEntryServicePort addEntry = context.service(AddTaxEntryServicePort.class);
        UpdateTaxEntryServicePort updateEntry = context.service(UpdateTaxEntryServicePort.class);
        RemoveTaxEntryServicePort removeEntry = context.service(RemoveTaxEntryServicePort.class);
        ExportTableServicePort exporter = context.service(ExportTableServicePort.class);
        Path folder = context.service(StorageLocation.class).folder().resolve("tax");
        context.contribute(UiExtensionPoints.MODULE, ui -> new TaxUiModule(report, setParameter, setBrackets, suggestedBrackets, setTrm, importCertificate, addEntry, updateEntry, removeEntry, exporter, folder, ui));
    }
}
