package io.github.gerarc.arqueo.domain.analytics.model;

import io.github.gerarc.arqueo.domain.shared.model.FactKind;

import java.util.UUID;

/** What a bank charge or yield is added under; year and account are unused in the movement-type table. */
public record ChargeKey(int year, UUID account, FactKind kind, String detail) {
}
