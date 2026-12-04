package io.github.gerarc.arqueo.uikit.util.convert;

import javafx.util.StringConverter;

import java.util.List;
import java.util.function.Function;

/**
 * A {@link StringConverter} for a choice control (combo box, choice box) over a fixed list of options. Each option
 * is shown with a caller-supplied label; reading text back returns the option with that label, or null.
 */
public final class LabeledConverter<T> extends StringConverter<T> {

    private final List<T> options;
    private final Function<T, String> label;

    public LabeledConverter(List<T> options, Function<T, String> label) {
        this.options = List.copyOf(options);
        this.label = label;
    }

    @Override
    public String toString(T option) {
        return option == null ? "" : label.apply(option);
    }

    @Override
    public T fromString(String text) {
        return options.stream().filter(option -> label.apply(option).equals(text)).findFirst().orElse(null);
    }
}
