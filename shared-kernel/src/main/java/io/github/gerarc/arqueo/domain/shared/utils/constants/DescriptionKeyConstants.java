package io.github.gerarc.arqueo.domain.shared.utils.constants;

import io.github.gerarc.arqueo.domain.shared.utils.DescriptionKey;

import java.util.regex.Pattern;

/** Constants of {@link DescriptionKey}. */
public final class DescriptionKeyConstants {

    private DescriptionKeyConstants() {
    }

    public static final Pattern DIGITS = Pattern.compile("\\d+");

    public static final Pattern SPACES = Pattern.compile("\\s+");
}
