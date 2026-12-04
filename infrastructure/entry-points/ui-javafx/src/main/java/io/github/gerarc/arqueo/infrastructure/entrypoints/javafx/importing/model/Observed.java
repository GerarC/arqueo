package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.viewmodel.ImportRowVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.viewmodel.ImportSummaryVm;

import java.util.List;

/** What one import run showed, for the startup check. */
public record Observed(Integer total, List<ImportRowVm> rows, ImportSummaryVm summary) {
}
