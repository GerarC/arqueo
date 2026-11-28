package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel;

import java.util.Map;

/** A failure ready for the screen: the code and parameters a controller translates through the message bundles. */
public record ErrorVm(String code, Map<String, String> params) {

    public ErrorVm {
        params = Map.copyOf(params);
    }
}
