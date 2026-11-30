package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model;

import java.util.Currency;
import java.util.List;

/**
 * A summary page with the movements pages that follow it.
 */
public record Section(Currency currency, Page summary, List<Page> details) {
}
