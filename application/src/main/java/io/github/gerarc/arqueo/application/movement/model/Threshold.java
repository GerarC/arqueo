package io.github.gerarc.arqueo.application.movement.model;

import io.github.gerarc.arqueo.domain.movement.model.MovementView;

public record Threshold(double limit) {

    public boolean exceeds(MovementView view) {
        return view.amount().amount().abs().doubleValue() > limit;
    }
}
