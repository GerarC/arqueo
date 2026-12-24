package io.github.gerarc.arqueo.application.shared.usecase;

import java.util.List;

/** Takes one argument from the call, one from the kernel and the contributions to a point. */
public final class PunctuatedGreeter implements Greeter {

    private final Greeter base;
    private final List<Integer> numbers;
    private final String punctuation;

    public PunctuatedGreeter(Greeter base, List<Integer> numbers, String punctuation) {
        this.base = base;
        this.numbers = numbers;
        this.punctuation = punctuation;
    }

    @Override
    public String greet() {
        return base.greet() + " " + numbers + punctuation;
    }
}
