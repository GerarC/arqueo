package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.archfixture.presenter;

import javafx.scene.control.Label;

/** Meta-test fixture: a presenter that reaches into JavaFX. The architecture rule must report it. */
@SuppressWarnings("unused")
public final class LeakingPresenter {

    private final Label label = null;
}
