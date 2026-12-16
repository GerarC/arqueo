package io.github.gerarc.arqueo.uikit.util.convert;

import java.util.function.Function;
import javafx.util.StringConverter;

/** Shows the items of a choice box or combo box with a label; the box is never edited, so text is not parsed back. */
public final class OptionConverter<T> extends StringConverter<T> {

    private final Function<T, String> label;

    public OptionConverter(Function<T, String> label) {
        this.label = label;
    }

    @Override
    public String toString(T option) {
        return option == null ? "" : label.apply(option);
    }

    @Override
    public T fromString(String text) {
        return null;
    }
}
