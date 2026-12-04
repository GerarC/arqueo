package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.viewmodel;

import io.github.gerarc.arqueo.uikit.theme.Tone;

import java.time.LocalDate;

/**
 * One statement of the documents table.
 *
 * @param from       first day of the period (for sorting)
 * @param periodText the period as text
 * @param parserText the parser name, translated when known
 * @param statusText the reconciliation outcome as text
 * @param statusTone the tone of the status badge
 * @param shaPrefix  the first characters of the file hash
 * @param sha        the full file hash, copied by the hash cell
 */
public record DocumentRowVm(LocalDate from, String periodText, String parserText, String statusText,
        Tone statusTone, String shaPrefix, String sha) {
}
