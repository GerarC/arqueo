package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.viewmodel.DetectionVm;

/** What the screen must be able to show. */
public interface DetectInternalTransfersPresenterView {

    void detected(DetectionVm detection);

    void detectionFailed(ErrorVm error);
}
