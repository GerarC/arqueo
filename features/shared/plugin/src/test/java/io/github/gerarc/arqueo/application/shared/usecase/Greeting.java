package io.github.gerarc.arqueo.application.shared.usecase;

/** A class the kernel builds by its constructor. */
public final class Greeting implements Greeter {

    private final StringBuilder name;

    public Greeting(StringBuilder name) {
        this.name = name;
    }

    @Override
    public String greet() {
        return "hello " + name;
    }
}
