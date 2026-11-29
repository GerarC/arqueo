package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.row;

/** An active match with its two movement ids. */
public record ActiveMatchRow(String matchId, String outflowMovementId, String inflowMovementId) {
}
