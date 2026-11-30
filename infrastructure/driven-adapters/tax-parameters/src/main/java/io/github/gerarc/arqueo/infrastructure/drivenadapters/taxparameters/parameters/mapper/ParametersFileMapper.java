package io.github.gerarc.arqueo.infrastructure.drivenadapters.taxparameters.parameters.mapper;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.taxparameters.parameters.utils.constants.ParametersFileMapperConstants.BRACKET;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.taxparameters.parameters.utils.constants.ParametersFileMapperConstants.TRM;

import io.github.gerarc.arqueo.domain.tax.model.ParameterStatus;
import io.github.gerarc.arqueo.domain.tax.model.TaxBracket;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameter;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameterKey;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Currency;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;

/**
 * Reads and writes the text of a year's parameters file: {@code key=value} lines, each numeric key followed by
 * {@code key.status=CONFIRMED|UNCONFIRMED|EMPTY}; income-tax rows as {@code bracket.N=fromUvt;marginalPercent};
 * exchange rates as {@code trm.USD=value}. A blank value means EMPTY. Unknown keys are ignored.
 */
public final class ParametersFileMapper {

    private ParametersFileMapper() {
    }

    public static TaxParameters parse(int year, Reader reader) throws IOException {
        Properties properties = new Properties();
        properties.load(reader);
        Map<TaxParameterKey, TaxParameter> values = new EnumMap<>(TaxParameterKey.class);
        for (TaxParameterKey key : TaxParameterKey.values()) {
            String raw = properties.getProperty(key.propertyName(), "").strip();
            if (raw.isEmpty()) {
                continue;
            }
            ParameterStatus status = ParameterStatus.valueOf(
                    properties.getProperty(key.propertyName() + ".status", "UNCONFIRMED").strip());
            if (status != ParameterStatus.EMPTY) {
                values.put(key, TaxParameter.of(new BigDecimal(raw), status));
            }
        }
        TreeMap<Integer, TaxBracket> rows = new TreeMap<>();
        Map<Currency, BigDecimal> trm = new java.util.HashMap<>();
        for (String name : properties.stringPropertyNames()) {
            String raw = properties.getProperty(name).strip();
            if (raw.isEmpty()) {
                continue;
            }
            if (name.startsWith(BRACKET)) {
                String[] parts = raw.split(";");
                rows.put(Integer.parseInt(name.substring(BRACKET.length())),
                        new TaxBracket(new BigDecimal(parts[0].strip()), new BigDecimal(parts[1].strip())));
            } else if (name.startsWith(TRM)) {
                trm.put(Currency.getInstance(name.substring(TRM.length())), new BigDecimal(raw));
            }
        }
        List<TaxBracket> brackets = new ArrayList<>(rows.values());
        return new TaxParameters(year, values, brackets, trm);
    }

    public static TaxParameters parse(int year, String text) {
        try {
            return parse(year, new StringReader(text));
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    public static String write(TaxParameters parameters) {
        StringBuilder out = new StringBuilder();
        out.append("# Tax parameters of taxable year ").append(parameters.year()).append(".\n");
        out.append("# Each value has a status: CONFIRMED (official source), UNCONFIRMED (check it) or EMPTY (fill it).\n");
        out.append("# Amounts are in UVT unless the name says percent. Nothing is assumed: an empty value that a\n");
        out.append("# calculation needs stops that calculation.\n");
        for (TaxParameterKey key : TaxParameterKey.values()) {
            TaxParameter parameter = parameters.get(key);
            out.append(key.propertyName()).append('=')
                    .append(parameter.value().map(BigDecimal::toPlainString).orElse("")).append('\n');
            out.append(key.propertyName()).append(".status=").append(parameter.status()).append('\n');
        }
        out.append("# Income-tax table (art. 241), one row per bracket: fromUvt;marginalPercent\n");
        for (int i = 0; i < parameters.brackets().size(); i++) {
            TaxBracket row = parameters.brackets().get(i);
            out.append(BRACKET).append(i + 1).append('=').append(row.fromUvt().toPlainString()).append(';')
                    .append(row.marginalPercent().toPlainString()).append('\n');
        }
        out.append("# Exchange rate (TRM) of 31 December per foreign currency, e.g. trm.USD=...\n");
        parameters.trm().entrySet().stream().sorted(Comparator.comparing(e -> e.getKey().getCurrencyCode()))
                .forEach(e -> out.append(TRM).append(e.getKey().getCurrencyCode()).append('=')
                        .append(e.getValue().toPlainString()).append('\n'));
        return out.toString();
    }
}
