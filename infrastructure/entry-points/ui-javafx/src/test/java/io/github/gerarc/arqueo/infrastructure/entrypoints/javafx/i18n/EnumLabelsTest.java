package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.domain.movement.model.MovementDirection;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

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
    void knownInstitutionCodeIsShownWithItsTranslation() {
        assertThat(englishLabels.institution("bancolombia")).isNotBlank().isNotEqualTo("bancolombia");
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
