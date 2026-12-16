package io.github.gerarc.arqueo.infrastructure.drivenadapters.taxparameters.parameters.adapter;

import io.github.gerarc.arqueo.domain.tax.model.*;
import io.github.gerarc.arqueo.domain.tax.model.ParameterStatus;
import io.github.gerarc.arqueo.domain.tax.model.TaxBracket;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameter;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameterKey;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Currency;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class FileTaxParametersAdapterTest {

    @TempDir
    Path directory;

    @Test
    void aYearWithNeitherFileNorBundledStartIsAbsent() {
        assertThat(new FileTaxParametersAdapter(directory).find(1999)).isEmpty();
    }

    @Test
    void saveAndFindKeepValuesStatusesBracketsAndTrm() {
        FileTaxParametersAdapter adapter = new FileTaxParametersAdapter(directory);
        TaxParameters saved = new TaxParameters(2031,
                Map.of(TaxParameterKey.UVT, TaxParameter.of(new BigDecimal("12345.5"), ParameterStatus.CONFIRMED),
                        TaxParameterKey.GMF_DEDUCTIBLE_PERCENT,
                        TaxParameter.of(BigDecimal.TEN, ParameterStatus.UNCONFIRMED)),
                List.of(new TaxBracket(BigDecimal.ZERO, BigDecimal.ZERO),
                        new TaxBracket(BigDecimal.valueOf(10), BigDecimal.valueOf(5))),
                Map.of(Currency.getInstance("USD"), new BigDecimal("4000.25")));

        adapter.save(saved);
        TaxParameters read = adapter.find(2031).orElseThrow();

        assertThat(read.get(TaxParameterKey.UVT).value()).contains(new BigDecimal("12345.5"));
        assertThat(read.get(TaxParameterKey.GMF_DEDUCTIBLE_PERCENT).status()).isEqualTo(ParameterStatus.UNCONFIRMED);
        assertThat(read.get(TaxParameterKey.GLOBAL_CAP_UVT).status()).isEqualTo(ParameterStatus.EMPTY);
        assertThat(read.brackets()).hasSize(2);
        assertThat(read.trm(Currency.getInstance("USD"))).contains(new BigDecimal("4000.25"));
    }

    @Test
    void theBundledYear2025IsCopiedToTheDirectoryAndEveryKeyIsKnown() throws Exception {
        FileTaxParametersAdapter adapter = new FileTaxParametersAdapter(directory);

        TaxParameters read = adapter.find(2025).orElseThrow();

        assertThat(Files.exists(directory.resolve("tax-parameters-2025.properties"))).isTrue();
        assertThat(read.get(TaxParameterKey.UVT).status()).isEqualTo(ParameterStatus.CONFIRMED);
        assertThat(read.get(TaxParameterKey.VOLUNTARY_PENSION_CAP_UVT).status()).isEqualTo(ParameterStatus.UNCONFIRMED);
        // the bundled table is a suggestion: it is in the file, and also offered apart to load on demand
        assertThat(read.brackets()).hasSize(7);
        assertThat(adapter.bundledBrackets(2025)).hasValueSatisfying(rows -> assertThat(rows).hasSize(7));
        assertThat(adapter.bundledBrackets(1999)).isEmpty();
        assertThat(Files.readString(directory.resolve("tax-parameters-2025.properties")))
                .contains("patrimonio.threshold.uvt=4500");
    }
}
