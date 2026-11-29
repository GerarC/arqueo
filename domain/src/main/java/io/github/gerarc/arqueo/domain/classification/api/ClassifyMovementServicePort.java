package io.github.gerarc.arqueo.domain.classification.api;

import io.github.gerarc.arqueo.domain.classification.model.ClassifyMovementCommand;

/** Sets or clears the classification the user gives to one movement. */
public interface ClassifyMovementServicePort {

    void classifyMovement(ClassifyMovementCommand command);
}
