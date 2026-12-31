package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.mapper;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.utils.constants.ClassificationErrorsConstants.INVALID_CATEGORY;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.utils.constants.ClassificationErrorsConstants.INVALID_RULE;

/**
 * Turns the codes of the classification use cases into texts. Rule and category validation errors carry a field and
 * a reason; each pair is mapped to its own bundle key (explicit keys, no dynamic ones). Any other code goes through
 * {@link CodeMessages}.
 */
public final class ClassificationErrors {

    private final Messages messages;
    private final CodeMessages codes;

    public ClassificationErrors(Messages messages) {
        this.messages = messages;
        this.codes = new CodeMessages(messages);
    }

    public String describe(ErrorVm error) {
        String reason = error.params().getOrDefault("reason", "");
        String field = error.params().getOrDefault("field", "");
        if (INVALID_RULE.equals(error.code())) {
            return switch (field + "." + reason) {
                case "pattern.blank" -> messages.get("classification.error.patternBlank");
                case "pattern.tooLong" -> messages.get("classification.error.patternTooLong");
                case "pattern.controlCharacters" -> messages.get("classification.error.patternControl");
                case "pattern.invalidRegex" -> messages.get("classification.error.patternRegex");
                case "pattern.noLettersOrDigits" -> messages.get("classification.error.patternNoLetters");
                case "institution.tooLong" -> messages.get("classification.error.institutionTooLong");
                case "minAmount.negative" -> messages.get("classification.error.minNegative");
                case "maxAmount.negative" -> messages.get("classification.error.maxNegative");
                case "maxAmount.belowMin" -> messages.get("classification.error.maxBelowMin");
                case "lastDayOfMonth.needsFirst" -> messages.get("classification.error.lastDayAlone");
                case "lastDayOfMonth.belowFirst" -> messages.get("classification.error.dayRange");
                case "dayOfMonth.outOfRange" -> messages.get("classification.error.dayOutOfRange");
                case "action.missing" -> messages.get("classification.error.actionMissing");
                default -> codes.describe(error.code(), error.params());
            };
        }
        if (INVALID_CATEGORY.equals(error.code())) {
            return switch (reason) {
                case "blank" -> messages.get("classification.error.categoryBlank");
                case "tooLong" -> messages.get("classification.error.categoryTooLong");
                case "controlCharacters" -> messages.get("classification.error.categoryControl");
                default -> codes.describe(error.code(), error.params());
            };
        }
        return codes.describe(error.code(), error.params());
    }
}
