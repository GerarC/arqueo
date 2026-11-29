package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.viewmodel;

import java.util.UUID;

/** One category as the list shows it; the name is the translated one for predefined categories. */
public record CategoryVm(UUID id, String nameText, String kindText, String originText, boolean builtin) {
}
