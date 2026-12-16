package io.github.gerarc.arqueo.application.classification.model;

import io.github.gerarc.arqueo.application.classification.exception.MatchTimeout;

/** A text that stops the regular expression engine when its time budget is spent. */
public record TimeLimited(String text, long deadline) implements CharSequence {

    @Override
    public int length() {
        return text.length();
    }

    @Override
    public char charAt(int index) {
        if (System.nanoTime() > deadline) {
            throw new MatchTimeout();
        }
        return text.charAt(index);
    }

    @Override
    public CharSequence subSequence(int start, int end) {
        return new TimeLimited(text.substring(start, end), deadline);
    }

    @Override
    public String toString() {
        return text;
    }
}
