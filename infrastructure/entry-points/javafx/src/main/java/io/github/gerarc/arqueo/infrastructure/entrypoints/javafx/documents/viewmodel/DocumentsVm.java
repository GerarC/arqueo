package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.viewmodel;

import java.util.List;

/**
 * The documents tab of one account and year: its statements, the days no statement covers and the places where
 * two statements do not chain.
 */
public record DocumentsVm(List<DocumentRowVm> rows, List<String> gaps, List<String> balanceBreaks) {

    public DocumentsVm {
        rows = List.copyOf(rows);
        gaps = List.copyOf(gaps);
        balanceBreaks = List.copyOf(balanceBreaks);
    }
}
