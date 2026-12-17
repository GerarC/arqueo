package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.utils.constants;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;

/** Constants of {@link Messages}. */
public final class MessagesConstants {

    private MessagesConstants() {
    }

    /** Base name of the bundles; both {@code _en} and {@code _es} variants must define the same keys. */
    public static final String BUNDLE_BASE_NAME = "io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.messages";

    /** Class-path resource where a UI module lists the base names of the bundles it ships (one per line). */
    public static final String BUNDLE_REGISTRY = "META-INF/arqueo/message-bundles";
}
