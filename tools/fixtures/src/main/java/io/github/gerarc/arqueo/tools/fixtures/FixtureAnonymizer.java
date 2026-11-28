package io.github.gerarc.arqueo.tools.fixtures;

import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.PageContent;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Replaces personal data in an extraction so it can be inspected or shared locally. Rules, in order:
 * <ol>
 *   <li>e-mail addresses become {@code user@example.com};</li>
 *   <li>every term of the user's list (names, streets, employers...) is replaced, ignoring case, by
 *       made-up letters of the same length;</li>
 *   <li>digit runs of seven or more digits (ID, account and phone numbers) become made-up digits of the
 *       same length, except {@code yyyyMMdd} dates;</li>
 *   <li>the file hash is replaced, so the fixture cannot be linked to the real file.</li>
 * </ol>
 * Amounts, balances and descriptions are NOT touched: the result is for local use only, never for git.
 */
public final class FixtureAnonymizer {

    /** One replacement made, for the report. */
    public record Replacement(String rule, String original, String replacement) {
    }

    /** The anonymized document and what was replaced. */
    public record Result(ExtractedDocument document, List<Replacement> replacements) {
    }

    private static final Pattern EMAIL = Pattern.compile("[\\w.+-]+@[\\w-]+(?:\\.[\\w-]+)+");
    private static final Pattern LONG_DIGITS = Pattern.compile("\\d{7,}");
    private static final Pattern COMPACT_DATE =
            Pattern.compile("(?:19|20)\\d{2}(?:0[1-9]|1[0-2])(?:0[1-9]|[12]\\d|3[01])");
    private static final String FAKE_EMAIL = "user@example.com";

    private final List<String> terms;

    public FixtureAnonymizer(List<String> terms) {
        this.terms = terms.stream().map(String::strip).filter(term -> !term.isEmpty()).toList();
    }

    public Result anonymize(ExtractedDocument document) {
        List<Replacement> replacements = new ArrayList<>();
        List<PageContent> pages = new ArrayList<>();
        for (PageContent page : document.pages()) {
            List<TextWord> words = new ArrayList<>();
            for (TextWord word : page.words()) {
                words.add(new TextWord(anonymize(word.text(), replacements), word.x(), word.y(), word.width(),
                        word.height()));
            }
            pages.add(new PageContent(page.pageNumber(), page.width(), page.height(), words));
        }
        String fakeHash = sha256Hex("anonymized:" + document.sha256());
        return new Result(new ExtractedDocument(fakeHash, pages), replacements);
    }

    private String anonymize(String text, List<Replacement> replacements) {
        String result = replaceAll(EMAIL, text, match -> FAKE_EMAIL, "email", replacements);
        for (String term : terms) {
            result = replaceAll(Pattern.compile(Pattern.quote(term), Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE),
                    result, match -> fakeLetters(match), "term", replacements);
        }
        return replaceAll(LONG_DIGITS, result,
                match -> COMPACT_DATE.matcher(match).matches() ? match : fakeDigits(match), "digits", replacements);
    }

    private static String replaceAll(Pattern pattern, String text, java.util.function.UnaryOperator<String> fake,
            String rule, List<Replacement> replacements) {
        Matcher matcher = pattern.matcher(text);
        StringBuilder out = new StringBuilder();
        while (matcher.find()) {
            String original = matcher.group();
            String replacement = fake.apply(original);
            if (!replacement.equals(original)) {
                replacements.add(new Replacement(rule, original, replacement));
            }
            matcher.appendReplacement(out, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(out);
        return out.toString();
    }

    /** Made-up digits of the same length, always different from the original. */
    static String fakeDigits(String original) {
        byte[] hash = sha256("digits:" + original);
        StringBuilder out = new StringBuilder(original.length());
        for (int i = 0; i < original.length(); i++) {
            int digit = Math.floorMod(hash[i % hash.length] + i, 10);
            if (digit == original.charAt(i) - '0') {
                digit = (digit + 1) % 10;
            }
            out.append((char) ('0' + digit));
        }
        return out.toString();
    }

    /** Made-up letters of the same length, keeping upper or lower case, different from the original. */
    static String fakeLetters(String original) {
        byte[] hash = sha256("letters:" + original.toLowerCase(Locale.ROOT));
        StringBuilder out = new StringBuilder(original.length());
        for (int i = 0; i < original.length(); i++) {
            char c = original.charAt(i);
            if (!Character.isLetter(c)) {
                out.append(c);
                continue;
            }
            char fake = (char) ('a' + Math.floorMod(hash[i % hash.length], 26));
            if (Character.toLowerCase(c) == fake) {
                fake = (char) ('a' + (fake - 'a' + 1) % 26);
            }
            out.append(Character.isUpperCase(c) ? Character.toUpperCase(fake) : fake);
        }
        return out.toString();
    }

    private static byte[] sha256(String text) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is required by the Java platform", e);
        }
    }

    private static String sha256Hex(String text) {
        return HexFormat.of().formatHex(sha256(text));
    }
}
