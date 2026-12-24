package io.github.gerarc.arqueo.application.audit.utils.entities;

import io.github.gerarc.arqueo.domain.movement.model.StatementLine;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.utils.DescriptionKey;

import java.time.LocalDate;
import java.util.UUID;

public record Key(UUID accountId, LocalDate date, Money amount, String descriptionKey) {
    public static Key of(StatementLine line) {
        return new Key(line.accountId(), line.date(), line.amount(), DescriptionKey.of(line.description()));
    }
}