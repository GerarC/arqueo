package io.github.gerarc.arqueo.domain.statement.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.statement.utils.constants.PortfolioPositionConstants;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Invented data: a made-up ticker, a made-up fund name and amounts. */
class PortfolioPositionTest {

    private static final SourceRef SOURCE = new SourceRef("8".repeat(64), 2, 7);
    private static final Money VALUE = Money.of("50000.00", "COP");

    private static PortfolioPosition withLabel(String label) {
        return new PortfolioPosition(PositionKind.FUND, label, Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), VALUE, SOURCE);
    }

    @Test
    void aLabelOfEightyCharactersIsTheLongestAccepted() {
        String eighty = "F".repeat(PortfolioPositionConstants.MAX_LABEL_LENGTH);

        assertThat(withLabel(eighty).label()).hasSize(80);
        assertThat(PortfolioPositionConstants.MAX_LABEL_LENGTH).isEqualTo(80);
    }

    @Test
    void aLabelOfEightyOneCharactersIsRefused() {
        assertThatThrownBy(() -> withLabel("F".repeat(PortfolioPositionConstants.MAX_LABEL_LENGTH + 1)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("1 to 80 characters");
    }

    @Test
    void anEmptyLabelIsRefused() {
        assertThatThrownBy(() -> withLabel(""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("1 to 80 characters");
    }

    @Test
    void aBlankLabelIsRefusedEvenWhenItIsOnlySpaces() {
        assertThatThrownBy(() -> withLabel("   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("1 to 80 characters");
    }

    @Test
    void aMissingLabelIsRefusedWithANullPointerException() {
        assertThatThrownBy(() -> withLabel(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void aPositionKeepsItsKindValueAndSource() {
        PortfolioPosition position = withLabel("EJEMPLO FONDO");

        assertThat(position.kind()).isEqualTo(PositionKind.FUND);
        assertThat(position.value()).isEqualTo(VALUE);
        assertThat(position.source()).isEqualTo(SOURCE);
        assertThat(position.quantity()).isEmpty();
        assertThat(position.unitPrice()).isEmpty();
        assertThat(position.acquiredOn()).isEmpty();
    }
}
