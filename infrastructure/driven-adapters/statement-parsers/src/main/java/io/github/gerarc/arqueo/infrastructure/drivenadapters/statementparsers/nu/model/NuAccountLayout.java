package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model;

/**
 * The texts that tell one layout of the Nu account statement from another.
 *
 * @param id parser id
 * @param anchor a text that appears on the summary page of this layout and of no other
 * @param creditsLabel label of the credits line of the summary box
 * @param debitsLabel label of the debits line of the summary box
 * @param movementsEnd a heading that closes the movements when the statement has no yield note
 */
public record NuAccountLayout(String id, String anchor, String creditsLabel, String debitsLabel, String movementsEnd) {
}
