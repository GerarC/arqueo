package io.github.gerarc.arqueo.domain.shared.utils;

import io.github.gerarc.arqueo.domain.shared.model.Fact;
import io.github.gerarc.arqueo.domain.shared.model.FactKind;
import io.github.gerarc.arqueo.domain.shared.model.FactMapping;
import io.github.gerarc.arqueo.domain.shared.model.FactSign;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FactMapperTest {

    private static final SourceRef SOURCE = new SourceRef("a".repeat(64), 1, 3);

    private static SourcedMoney pesos(int amount) {
        return new SourcedMoney(new Money(BigDecimal.valueOf(amount), Currency.getInstance("COP")), SOURCE);
    }

    private static final Map<String, FactMapping> DICTIONARY = Map.of(
            "fee", new FactMapping(FactKind.FEE_CHARGED, FactSign.NEGATED, "management"),
            "absent", new FactMapping(FactKind.TAX, FactSign.NEGATED, ""));

    @Test
    void translatesWhatIsPrintedTurningTheSignAndKeepingTheSource() {
        assertThat(FactMapper.map(Map.of("fee", pesos(100), "total", pesos(900)), DICTIONARY, Set.of("total")))
                .containsExactly(new Fact(FactKind.FEE_CHARGED, "management", pesos(-100)));
    }

    @Test
    void refusesAFigureNobodyDeclared() {
        assertThatThrownBy(() -> FactMapper.map(Map.of("surprise", pesos(1)), DICTIONARY, Set.of()))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("surprise");
    }
}
