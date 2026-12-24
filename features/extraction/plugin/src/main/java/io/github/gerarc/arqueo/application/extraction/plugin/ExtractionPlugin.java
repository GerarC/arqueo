package io.github.gerarc.arqueo.application.extraction.plugin;

import io.github.gerarc.arqueo.application.extraction.usecase.ExtractDocumentUseCase;
import io.github.gerarc.arqueo.application.extraction.usecase.OpenProtectedDocumentUseCase;
import io.github.gerarc.arqueo.domain.extraction.api.ExtractDocumentServicePort;
import io.github.gerarc.arqueo.domain.extraction.api.OpenProtectedDocumentServicePort;
import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

/** System plugin "extraction": builds the use cases of the feature and offers them as services. */
public final class ExtractionPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("extraction", "1", "Extraction");
    }

    @Override
    public void configure(Registry registry) {
        registry.provide(ExtractDocumentServicePort.class)
                .with(ExtractDocumentUseCase.class);
        registry.provide(OpenProtectedDocumentServicePort.class)
                .with(OpenProtectedDocumentUseCase.class);
    }
}
