package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.utils.constants;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.repository.MovementClassificationRepository;

/** Constants of {@link MovementClassificationRepository}. */
public final class MovementClassificationRepositoryConstants {

    private MovementClassificationRepositoryConstants() {
    }

    public static final String LIVE_SOURCE =
            " FROM movement_source ms"
                    + " JOIN statement s ON s.id = ms.statement_id"
                    + " JOIN document d ON d.id = s.document_id"
                    + " WHERE ms.movement_id = m.id AND ms.deleted_at IS NULL AND s.deleted_at IS NULL"
                    + " AND d.deleted_at IS NULL AND d.status = 'IMPORTED'";
}
