package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.demo.model;

import io.github.gerarc.arqueo.domain.statement.model.TransactionType;

import java.time.LocalDate;

public record Row(LocalDate date, long amount, TransactionType type, String description) {
}
