package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model;

import io.github.gerarc.arqueo.domain.extraction.model.TextWord;

/**
 * A line of a summary box of the older credit card layout: its normalized label and the amount word at its end.
 *
 * @param key    the label without its leading sign, normalized
 * @param amount the amount word
 */
public record BancolombiaLegacyCardLabelled(String key, TextWord amount) {
}
