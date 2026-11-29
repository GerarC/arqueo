package io.github.gerarc.arqueo.domain.tax.model;

import io.github.gerarc.arqueo.domain.tax.exception.MissingTaxParametersException;
import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Everything the tax calculations take from the configuration of one taxable year: the numeric parameters, the
 * income-tax table and the exchange rate (TRM) of 31 December per foreign currency. Keys that are absent count as
 * EMPTY. Requiring an EMPTY value raises {@link MissingTaxParametersException}; nothing is ever assumed.
 */
public record TaxParameters(int year, Map<TaxParameterKey, TaxParameter> values, List<TaxBracket> brackets,
        Map<Currency, BigDecimal> trm) {

    public TaxParameters {
        Objects.requireNonNull(values, "values");
        values = Map.copyOf(values);
        brackets = List.copyOf(brackets);
        trm = Map.copyOf(trm);
    }

    /** A year with no value at all. */
    public static TaxParameters blank(int year) {
        return new TaxParameters(year, Map.of(), List.of(), Map.of());
    }

    public TaxParameter get(TaxParameterKey key) {
        return values.getOrDefault(key, TaxParameter.empty());
    }

    /** The value of the key; fails when it is EMPTY. */
    public BigDecimal require(TaxParameterKey key) {
        return get(key).value().orElseThrow(() -> new MissingTaxParametersException(year, key.propertyName()));
    }

    /** The TRM of 31 December of the currency, when the user entered it. */
    public Optional<BigDecimal> trm(Currency currency) {
        return Optional.ofNullable(trm.get(currency));
    }

    /** An amount of UVT in pesos; fails when the UVT is EMPTY. */
    public BigDecimal pesos(BigDecimal uvtAmount) {
        return require(TaxParameterKey.UVT).multiply(uvtAmount);
    }
}
