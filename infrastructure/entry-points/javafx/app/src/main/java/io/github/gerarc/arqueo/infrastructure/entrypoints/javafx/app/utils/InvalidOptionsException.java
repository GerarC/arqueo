package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.utils;

/** Thrown for an option that is unknown or has a bad value; the message is meant for the console. */
public final class InvalidOptionsException extends IllegalArgumentException {
    private static final long serialVersionUID = 1L;

    public InvalidOptionsException(String message) {
        super(message);
    }
}
