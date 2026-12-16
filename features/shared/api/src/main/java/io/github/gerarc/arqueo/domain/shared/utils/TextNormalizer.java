package io.github.gerarc.arqueo.domain.shared.utils;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

/**
 * Builds comparison keys that ignore accents, case, spaces and punctuation, so labels can be found even
 * when a PDF splits or spaces words oddly (e.g. "adm inistradora").
 */
public final class TextNormalizer {

    private TextNormalizer() {
    }

    /** {@code "PÁGINA:"} becomes {@code "PAGINA"}; {@code "FIN ESTADO"} becomes {@code "FINESTADO"}. */
    public static String key(String text) {
        String decomposed = Normalizer.normalize(text, Normalizer.Form.NFD);
        StringBuilder out = new StringBuilder(decomposed.length());
        for (int i = 0; i < decomposed.length(); i++) {
            char c = decomposed.charAt(i);
            if (Character.getType(c) == Character.NON_SPACING_MARK) {
                continue;
            }
            if (Character.isLetterOrDigit(c)) {
                out.append(Character.toUpperCase(c));
            }
        }
        return out.toString().toUpperCase(Locale.ROOT);
    }

    public static String key(List<String> words) {
        return key(String.join(" ", words));
    }
}
