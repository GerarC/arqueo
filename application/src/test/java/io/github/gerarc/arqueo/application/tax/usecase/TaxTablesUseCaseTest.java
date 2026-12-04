package io.github.gerarc.arqueo.application.tax.usecase;

import io.github.gerarc.arqueo.domain.tax.exception.InvalidTaxTableException;
import io.github.gerarc.arqueo.domain.tax.model.SetTaxBracketsCommand;
import io.github.gerarc.arqueo.domain.tax.model.SetTrmCommand;
import io.github.gerarc.arqueo.domain.tax.model.TaxBracket;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;
import io.github.gerarc.arqueo.domain.tax.spi.TaxParametersPort;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** The income-tax table and the exchange rates a year keeps: ordering, validation and removal. */
class TaxTablesUseCaseTest {

    private static final Currency USD = Currency.getInstance("USD");

    /** A parameters file held in memory. */
    private static final class MemoryFile implements TaxParametersPort {
        private TaxParameters saved;

        @Override
        public Optional<TaxParameters> find(int year) {
            return Optional.ofNullable(saved);
        }

        @Override
        public void save(TaxParameters parameters) {
            saved = parameters;
        }
    }

    private static TaxBracket bracket(String from, String rate) {
        return new TaxBracket(new BigDecimal(from), new BigDecimal(rate));
    }

    @Test
    void theTableIsStoredInOrderOfItsStartAndTwoRowsCannotStartAtTheSameUvt() {
        MemoryFile file = new MemoryFile();
        SetTaxBracketsUseCase useCase = new SetTaxBracketsUseCase(file);

        TaxParameters saved = useCase.setTaxBrackets(new SetTaxBracketsCommand(2030,
                List.of(bracket("100", "10"), bracket("0", "0"), bracket("200", "20"))));

        assertThat(saved.brackets()).extracting(b -> b.fromUvt().intValue()).containsExactly(0, 100, 200);
        assertThat(file.saved).isEqualTo(saved);
        assertThatThrownBy(() -> useCase.setTaxBrackets(new SetTaxBracketsCommand(2030,
                List.of(bracket("0", "0"), bracket("0", "5")))))
                .isInstanceOf(InvalidTaxTableException.class).hasMessageContaining("duplicateBracket");
        assertThatThrownBy(() -> useCase.setTaxBrackets(new SetTaxBracketsCommand(2030, List.of(bracket("0", "101")))))
                .isInstanceOf(InvalidTaxTableException.class).hasMessageContaining("invalidRate");
    }

    @Test
    void aTrmIsSetAndRemovedPerCurrencyAndPesosOrANonPositiveRateAreRejected() {
        MemoryFile file = new MemoryFile();
        SetTrmUseCase useCase = new SetTrmUseCase(file);

        useCase.setTrm(new SetTrmCommand(2030, USD, Optional.of(new BigDecimal("4000.5"))));
        assertThat(file.saved.trm(USD)).contains(new BigDecimal("4000.5"));

        useCase.setTrm(new SetTrmCommand(2030, USD, Optional.empty()));
        assertThat(file.saved.trm(USD)).isEmpty();

        assertThatThrownBy(() -> useCase.setTrm(new SetTrmCommand(2030, Currency.getInstance("COP"),
                Optional.of(BigDecimal.ONE)))).isInstanceOf(InvalidTaxTableException.class);
        assertThatThrownBy(() -> useCase.setTrm(new SetTrmCommand(2030, USD, Optional.of(BigDecimal.ZERO))))
                .isInstanceOf(InvalidTaxTableException.class);
    }
}
