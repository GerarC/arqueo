package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n;

import java.util.Map;
import io.github.gerarc.arqueo.domain.statement.model.ParserFormat;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.domain.movement.model.MovementDirection;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class EnumLabelsTest {

    private final EnumLabels englishLabels = new EnumLabels(new Messages(SupportedLanguage.ENGLISH));
    private final EnumLabels spanishLabels = new EnumLabels(new Messages(SupportedLanguage.SPANISH));

    @Test
    void everyReconciliationStatusHasAVisibleTextInBothLanguages() {
        assertAllLabelled(ReconciliationStatus.values(), englishLabels::reconciliation);
        assertAllLabelled(ReconciliationStatus.values(), spanishLabels::reconciliation);
    }

    @Test
    void everyDocumentStatusHasAVisibleTextInBothLanguages() {
        assertAllLabelled(DocumentStatus.values(), englishLabels::documentStatus);
        assertAllLabelled(DocumentStatus.values(), spanishLabels::documentStatus);
    }

    @Test
    void everyAccountKindHasAVisibleTextInBothLanguages() {
        assertAllLabelled(AccountKind.values(), englishLabels::accountKind);
        assertAllLabelled(AccountKind.values(), spanishLabels::accountKind);
    }

    @Test
    void everyMovementDirectionHasAVisibleTextInBothLanguages() {
        assertAllLabelled(MovementDirection.values(), englishLabels::direction);
        assertAllLabelled(MovementDirection.values(), spanishLabels::direction);
    }

    @Test
    void everySupportedLanguageHasAVisibleTextInBothLanguages() {
        assertAllLabelled(SupportedLanguage.values(), englishLabels::language);
        assertAllLabelled(SupportedLanguage.values(), spanishLabels::language);
    }

    @Test
    void reconciliationLabelsAreDifferentFromEachOtherInEnglish() {
        assertDistinct(ReconciliationStatus.values(), englishLabels::reconciliation);
    }

    @Test
    void movementDirectionLabelsAreDifferentFromEachOtherInSpanish() {
        assertDistinct(MovementDirection.values(), spanishLabels::direction);
    }

    @Test
    void labelsOfTheSameValueDifferBetweenLanguages() {
        assertThat(englishLabels.reconciliation(ReconciliationStatus.RECONCILED))
                .isNotEqualTo(spanishLabels.reconciliation(ReconciliationStatus.RECONCILED));
    }

    @Test
    void unknownInstitutionCodeIsShownAsItIs() {
        assertThat(englishLabels.institution("made-up-bank")).isEqualTo("made-up-bank");
    }

    @Test
    void institutionAndParserNamesComeFromWhatTheParsersDeclare() {
        ParserFormat card = new ParserFormat(new Institution("made-up-bank"), "Made Up Bank", "MUB",
                AccountKind.CREDIT_CARD);
        EnumLabels labels = new EnumLabels(new Messages(SupportedLanguage.ENGLISH), () -> Map.of("made-up-card", card));

        assertThat(labels.institution("made-up-bank")).isEqualTo("Made Up Bank");
        assertThat(labels.shortInstitution("made-up-bank")).isEqualTo("MUB");
        assertThat(labels.parser("made-up-card")).isEqualTo("Made Up Bank credit card");
        assertThat(labels.parser("gone-parser")).isEqualTo("gone-parser");
    }

    private static <E extends Enum<E>> void assertAllLabelled(E[] values, Function<E, String> label) {
        for (E value : values) {
            assertThat(label.apply(value)).as("label of %s", value).isNotBlank();
        }
    }

    private static <E extends Enum<E>> void assertDistinct(E[] values, Function<E, String> label) {
        List<String> texts = Arrays.stream(values).map(label).toList();
        assertThat(texts.stream().collect(Collectors.toSet())).hasSize(values.length);
    }
}
