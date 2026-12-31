package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.utils.constants;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.repository.ClassificationRuleRepository;

/** Constants of {@link ClassificationRuleRepository}. */
public final class ClassificationRuleRepositoryConstants {

    private ClassificationRuleRepositoryConstants() {
    }

    public static final String COLUMNS =
            "SELECT id, priority, enabled, builtin, match_mode, pattern, account_kind, institution, sign,"
                    + " transaction_type, category_id, min_amount, max_amount, day_of_month, last_day_of_month FROM classification_rule WHERE deleted_at IS NULL";
}
