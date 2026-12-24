package io.github.gerarc.arqueo.application.shared.usecase;

/** A factory interface: the argument arrives with the call. */
public interface GreeterFactory {

    Greeter create(String punctuation);
}
