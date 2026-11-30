package io.github.gerarc.arqueo.application.movement.model;

import io.github.gerarc.arqueo.domain.movement.model.MovementView;
import io.github.gerarc.arqueo.domain.movement.model.StatementLine;

public record Group(MovementView view, StatementLine primary) {
}
