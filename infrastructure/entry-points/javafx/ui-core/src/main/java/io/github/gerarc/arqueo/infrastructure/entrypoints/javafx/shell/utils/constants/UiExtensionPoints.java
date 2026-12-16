package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiModuleFactory;
import io.github.gerarc.arqueo.domain.shared.model.ExtensionPoint;

/** The extension points of the window: the program that builds it owns them and asks the kernel for what is contributed. */
public final class UiExtensionPoints {

    private UiExtensionPoints() {
    }

    /** The views of a feature, built for each window. */
    public static final ExtensionPoint<UiModuleFactory> MODULE =
            new ExtensionPoint<>("ui.module", UiModuleFactory.class);
}
