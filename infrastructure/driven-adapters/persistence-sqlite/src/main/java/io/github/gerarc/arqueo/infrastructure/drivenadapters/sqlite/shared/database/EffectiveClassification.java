package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database;

/**
 * The one place that says how the effective type and category of a movement are read (phase 6f). Every query that
 * shows or adds up movements uses these fragments, so no screen can disagree with another.
 *
 * <p>Precedence, highest first: a classification the user set by hand (MANUAL), an active internal-transfer match
 * (type INTERNAL_TRANSFER, no category: it is neutral), the first enabled rule that matched (RULE) and, last, the
 * type the parser read ({@code movement.type}). The type and the category are decided separately: a manual
 * classification that sets only a category leaves the type to the next level.
 *
 * <p>The queries must name the movement table {@code m} and add #JOIN after their other joins.
 */
public final class EffectiveClassification {

    private EffectiveClassification() {
    }
}
