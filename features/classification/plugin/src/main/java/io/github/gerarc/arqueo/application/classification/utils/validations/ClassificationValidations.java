package io.github.gerarc.arqueo.application.classification.utils.validations;

import io.github.gerarc.arqueo.application.classification.utils.constants.ClassificationLimits;
import io.github.gerarc.arqueo.domain.classification.exception.InvalidCategoryException;


/** Validations of the rules and categories the user writes. They throw domain exceptions with a code. */
public final class ClassificationValidations {

    private ClassificationValidations() {
    }

    /** Returns the name trimmed, or throws {@link InvalidCategoryException}. */
    public static String categoryName(String name) {
        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            throw new InvalidCategoryException("blank");
        }
        if (trimmed.length() > ClassificationLimits.MAX_CATEGORY_NAME_LENGTH) {
            throw new InvalidCategoryException("tooLong");
        }
        if (hasControlCharacters(trimmed)) {
            throw new InvalidCategoryException("controlCharacters");
        }
        return trimmed;
    }

    public static boolean hasControlCharacters(String text) {
        return text.chars().anyMatch(Character::isISOControl);
    }
}
