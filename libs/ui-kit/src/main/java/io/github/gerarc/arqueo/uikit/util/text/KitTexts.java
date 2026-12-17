package io.github.gerarc.arqueo.uikit.util.text;

import java.util.function.Function;

/**
 * Where the application tells the kit which texts to use (the kit has no resource bundles of its own). Set once at
 * start-up; components ask for a text when they are built.
 */
public final class KitTexts {

    private static volatile Function<KitText, String> provider = KitText::fallback;

    private KitTexts() {
    }

    /** Uses the given function for every text of the kit (null goes back to the English fallbacks). */
    public static void use(Function<KitText, String> texts) {
        provider = texts == null ? KitText::fallback : texts;
    }

    public static String get(KitText text) {
        return provider.apply(text);
    }
}
