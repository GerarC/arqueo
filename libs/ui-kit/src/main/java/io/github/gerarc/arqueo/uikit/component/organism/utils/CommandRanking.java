package io.github.gerarc.arqueo.uikit.component.organism.utils;

import io.github.gerarc.arqueo.uikit.component.organism.model.Command;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.CommandPaletteConstants.SCORE_CONTAINED;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.CommandPaletteConstants.SCORE_SCATTERED;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.CommandPaletteConstants.SCORE_WORD_START;

/**
 * Filters and orders the commands of the palette for what the user typed. Accents and case do not matter. Every
 * word typed must match: best when it starts a word of the command ("conf" in "Open configuration"), then when it
 * is somewhere inside, and last when its letters appear in order ("cfg" in "configuration"). Better matches come
 * first; equal ones keep the order they were given in.
 */
public final class CommandRanking {

    private CommandRanking() {
    }

    public static List<Command> rank(List<Command> commands, String query) {
        List<String> words = List.of(fold(query).split("\\s+"));
        if (fold(query).isEmpty()) {
            return new ArrayList<>(commands);
        }
        record Scored(Command command, int score) {
        }
        List<Scored> scored = new ArrayList<>();
        for (Command command : commands) {
            String text = fold(command.group() + " " + command.title());
            int total = 0;
            for (String word : words) {
                int score = score(text, word);
                if (score < 0) {
                    total = -1;
                    break;
                }
                total += score;
            }
            if (total >= 0) {
                scored.add(new Scored(command, total));
            }
        }
        scored.sort((a, b) -> Integer.compare(a.score(), b.score()));
        return scored.stream().map(Scored::command).toList();
    }

    /** Lower case without accents, so "configuracion" finds "Configuración". */
    public static String fold(String text) {
        return Normalizer.normalize(text == null ? "" : text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).strip();
    }

    private static int score(String text, String word) {
        if (text.startsWith(word) || text.contains(" " + word) || text.contains("-" + word)) {
            return SCORE_WORD_START;
        }
        if (text.contains(word)) {
            return SCORE_CONTAINED;
        }
        int at = 0;
        for (char letter : word.toCharArray()) {
            at = text.indexOf(letter, at);
            if (at < 0) {
                return -1;
            }
            at++;
        }
        return SCORE_SCATTERED;
    }
}
