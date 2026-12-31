package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.utils;

import io.github.gerarc.arqueo.domain.classification.model.MatchMode;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.model.UnclassifiedFilter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.viewmodel.UnclassifiedVm;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * Applies an {@link UnclassifiedFilter} to the list. Text is compared as a rule compares it: contains and prefix on the
 * description without accents, spaces or punctuation, a regular expression on the description as printed. Pure.
 */
public final class UnclassifiedMatcher {

    private UnclassifiedMatcher() {
    }

    public static List<UnclassifiedVm> apply(UnclassifiedFilter filter, List<UnclassifiedVm> rows) {
        if (filter.isNone()) {
            return rows;
        }
        Map<String, Integer> repeats = filter.repeatedOnly() ? countByKey(rows) : Map.of();
        String key = TextNormalizer.key(filter.text());
        Pattern regex = regexOf(filter);
        boolean hasText = !filter.text().isBlank();
        if (hasText && filter.mode() == MatchMode.REGEX
                && regex == null) {
            return List.of();
        }
        return rows.stream().filter(row -> matches(filter, row, hasText, key, regex, repeats)).toList();
    }

    /** Whether the text is a regular expression that compiles (any text is fine for the other modes). */
    public static boolean validText(UnclassifiedFilter filter) {
        return filter.text().isBlank() || filter.mode() != MatchMode.REGEX
                || regexOf(filter) != null;
    }

    private static boolean matches(UnclassifiedFilter f, UnclassifiedVm row, boolean hasText, String key, Pattern regex,
            Map<String, Integer> repeats) {
        var movement = row.movement();
        boolean ok = f.sign().accepts(row.amount())
                && f.min().map(min -> row.amount().abs().compareTo(min) >= 0).orElse(true)
                && f.max().map(max -> row.amount().abs().compareTo(max) <= 0).orElse(true)
                && f.account().map(id -> id.equals(movement.accountId())).orElse(true)
                && f.kind().map(kind -> kind == movement.accountKind()).orElse(true)
                && f.institution().map(code -> code.equalsIgnoreCase(movement.institution())).orElse(true)
                && f.from().map(from -> !row.date().isBefore(from)).orElse(true)
                && f.to().map(to -> !row.date().isAfter(to)).orElse(true)
                && f.day().map(day -> row.date().getDayOfMonth() >= day
                        && row.date().getDayOfMonth() <= f.lastDay().orElse(day)).orElse(true)
                && (!f.repeatedOnly() || repeats.getOrDefault(TextNormalizer.key(row.description()), 0) > 1);
        return ok && (!hasText || textMatches(f, row.description(), key, regex));
    }

    private static boolean textMatches(UnclassifiedFilter f, String description, String key, Pattern regex) {
        return switch (f.mode()) {
            case CONTAINS -> !key.isEmpty() && TextNormalizer.key(description).contains(key);
            case PREFIX -> !key.isEmpty() && TextNormalizer.key(description).startsWith(key);
            case REGEX -> regex != null && regex.matcher(description).find();
        };
    }

    private static Pattern regexOf(UnclassifiedFilter filter) {
        if (filter.mode() != MatchMode.REGEX
                || filter.text().isBlank()) {
            return null;
        }
        try {
            return Pattern.compile(filter.text(), Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
        } catch (PatternSyntaxException _) {
            return null;
        }
    }

    private static Map<String, Integer> countByKey(List<UnclassifiedVm> rows) {
        Map<String, Integer> counts = new HashMap<>();
        rows.forEach(row -> counts.merge(TextNormalizer.key(row.description()), 1, Integer::sum));
        return counts;
    }
}
