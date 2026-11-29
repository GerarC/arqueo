package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.mapper;

import io.github.gerarc.arqueo.domain.export.model.TabularExport;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.tax.model.EquityLine;
import io.github.gerarc.arqueo.domain.tax.model.EquityReport;
import io.github.gerarc.arqueo.domain.tax.model.FilingConditionKind;
import io.github.gerarc.arqueo.domain.tax.model.FilingConditionResult;
import io.github.gerarc.arqueo.domain.tax.model.ParameterStatus;
import io.github.gerarc.arqueo.domain.tax.model.SimulationLine;
import io.github.gerarc.arqueo.domain.tax.model.TaxEntry;
import io.github.gerarc.arqueo.domain.tax.model.TaxEntryBlock;
import io.github.gerarc.arqueo.domain.tax.model.TaxIncomeReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameterKey;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;
import io.github.gerarc.arqueo.domain.tax.model.TaxReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxWarning;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.viewmodel.BracketVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.viewmodel.ParameterVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.viewmodel.TaxEntryVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.viewmodel.TaxRowVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.viewmodel.TrmVm;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.UUID;
import java.util.function.Function;

/**
 * Turns the tax report into the lines of the window's tables and into the table of the exported file. A line keeps
 * its amount apart from its text so the screen can format it (currency symbol, grouping) while the file holds the
 * plain number.
 */
public final class TaxMapper {

    private static final Currency COP = Currency.getInstance("COP");

    /** One line before formatting: an amount or a text, and a note. */
    public record Cell(String label, Optional<BigDecimal> amount, String text, String note) {
    }

    private final Messages messages;
    private final DisplayFormats formats;
    private final Function<UUID, Optional<String>> accountLabels;

    /** @param accountLabels the name or alias the application shows for an account id, when it knows it */
    public TaxMapper(Messages messages, DisplayFormats formats, Function<UUID, Optional<String>> accountLabels) {
        this.messages = messages;
        this.formats = formats;
        this.accountLabels = accountLabels;
    }

    // ---------------------------------------------------------------------------------------------------- screen

    public List<TaxRowVm> rows(List<Cell> cells) {
        return cells.stream().map(c -> new TaxRowVm(c.label(), display(c), c.note())).toList();
    }

    public List<TaxEntryVm> entries(List<TaxEntry> entries) {
        return entries.stream().map(e -> new TaxEntryVm(e, blockLabel(e.block()), formats.money(e.amount()))).toList();
    }

    /** The numeric parameters of the year; the income-tax table and the exchange rates have their own tables. */
    public List<ParameterVm> parameters(TaxParameters parameters) {
        List<ParameterVm> rows = new ArrayList<>();
        for (TaxParameterKey key : TaxParameterKey.values()) {
            var parameter = parameters.get(key);
            rows.add(new ParameterVm(key, key.propertyName(),
                    parameter.value().map(BigDecimal::toPlainString).orElse("—"), status(parameter.status())));
        }
        return rows;
    }

    public List<BracketVm> brackets(TaxParameters parameters) {
        return parameters.brackets().stream().map(b -> new BracketVm(b, b.fromUvt().toPlainString(),
                b.marginalPercent().toPlainString() + " %")).toList();
    }

    public List<TrmVm> trm(TaxParameters parameters) {
        return byCode(parameters).entrySet().stream().map(e -> new TrmVm(Currency.getInstance(e.getKey()),
                e.getValue(), e.getKey(), e.getValue().toPlainString())).toList();
    }

    private static Map<String, BigDecimal> byCode(TaxParameters parameters) {
        Map<String, BigDecimal> result = new TreeMap<>();
        parameters.trm().forEach((currency, rate) -> result.put(currency.getCurrencyCode(), rate));
        return result;
    }

    // ---------------------------------------------------------------------------------------------------- sections

    public List<Cell> filing(TaxReport report) {
        if (report.filing().isEmpty()) {
            return List.of(unavailable());
        }
        List<Cell> cells = new ArrayList<>();
        for (FilingConditionResult c : report.filing().get().conditions()) {
            String label = text("tax.filing.condition.", camel(c.kind().name()));
            String met = messages.get(c.met() ? "tax.filing.met" : "tax.filing.notMet");
            if (c.kind() == FilingConditionKind.VAT_RESPONSIBLE) {
                cells.add(new Cell(label, Optional.empty(), messages.get(c.met() ? "tax.yes" : "tax.no"), met));
            } else {
                String note = messages.get("tax.filing.note", c.thresholdUvt().orElseThrow().toPlainString(),
                        money(c.thresholdPesos().orElseThrow()), met);
                cells.add(new Cell(label, c.value(), "", note));
            }
        }
        cells.add(new Cell(messages.get("tax.filing.result"), Optional.empty(),
                messages.get(report.filing().get().obligated() ? "tax.filing.obligated" : "tax.filing.notObligated"),
                ""));
        return cells;
    }

    public List<Cell> equity(EquityReport equity) {
        List<Cell> cells = new ArrayList<>();
        cells.add(heading("tax.equity.assets"));
        equity.assets().forEach(line -> cells.add(equityCell(line)));
        cells.add(heading("tax.equity.debts"));
        equity.debts().forEach(line -> cells.add(equityCell(line)));
        cells.add(total("tax.equity.gross", equity.grossEquity()));
        cells.add(total("tax.equity.debtsTotal", equity.debtsTotal()));
        cells.add(total("tax.equity.net", equity.netEquity()));
        return cells;
    }

    private Cell equityCell(EquityLine line) {
        String note = formats.date(line.asOf());
        if (!line.original().currency().equals(COP)) {
            note += " · " + formats.money(line.original());
        }
        String label = line.accountId().flatMap(accountLabels).orElse(line.label());
        return new Cell(label, line.pesos(), line.pesos().isPresent() ? "" : "—", note);
    }

    public List<Cell> income(TaxIncomeReport income) {
        return List.of(
                total("tax.income.laborGross", income.laborGross()),
                total("tax.income.mandatoryHealth", income.mandatoryHealth()),
                total("tax.income.mandatoryPension", income.mandatoryPension()),
                total("tax.income.voluntaryPensionAfc", income.voluntaryPensionAfc()),
                total("tax.income.laborWithholding", income.laborWithholding()),
                total("tax.income.interestFromStatements", income.interestFromStatements()),
                total("tax.income.capitalManual", income.capitalManual()),
                total("tax.income.withholdingFromStatements", income.withholdingFromStatements()),
                total("tax.income.capitalWithholdingManual", income.capitalWithholdingManual()),
                total("tax.income.gmfPaid", income.gmfPaid()),
                total("tax.income.dividends", income.dividends()),
                total("tax.income.dividendWithholding", income.dividendWithholding()),
                total("tax.income.occasionalGains", income.occasionalGains()),
                total("tax.income.totalWithholdings", income.totalWithholdings()));
    }

    public List<Cell> simulation(TaxReport report) {
        if (report.simulation().isEmpty()) {
            return List.of(unavailable());
        }
        List<Cell> cells = new ArrayList<>();
        for (SimulationLine line : report.simulation().get().lines()) {
            String note = line.box().map(box -> messages.get("tax.box", box)).orElse("");
            cells.add(new Cell(text("tax.line.", line.code()), Optional.of(line.pesos()), "", note));
        }
        return cells;
    }

    public List<Cell> checklist(List<String> codes) {
        return codes.stream().map(code -> new Cell(text("tax.checklist.", code), Optional.empty(), "", ""))
                .toList();
    }

    public List<Cell> warnings(List<TaxWarning> warnings) {
        return warnings.stream().map(w -> new Cell(warning(w), Optional.empty(), "", "")).toList();
    }

    /**
     * The text of a warning. The arguments of a text are the values of its parameters in the alphabetical order of
     * their names (for example {parameter, year} gives {0} = parameter, {1} = year).
     */
    public String warning(TaxWarning warning) {
        TreeMap<String, String> params = new TreeMap<>(warning.params());
        // the account of a warning is shown with the name the application gives it
        Optional.ofNullable(params.get("id")).flatMap(this::accountLabel)
                .ifPresent(label -> params.put("account", label));
        // the income-tax table is not a key of the parameters file: it gets a name of its own
        if ("bracket".equals(params.get("parameter"))) {
            params.put("parameter", messages.get("tax.parameter.bracketName"));
        }
        return messages.find("warning." + warning.code(), params.values().toArray()).orElse(warning.code());
    }

    // ---------------------------------------------------------------------------------------------------- export

    /** The file: section, item, value (plain number or text) and note, with every section one after the other. */
    public TabularExport export(TaxReport report) {
        List<List<String>> rows = new ArrayList<>();
        add(rows, "tax.section.filing", filing(report));
        add(rows, "tax.section.equity", equity(report.equity()));
        add(rows, "tax.section.income", income(report.income()));
        add(rows, "tax.section.simulation", simulation(report));
        List<Cell> entries = new ArrayList<>();
        for (TaxEntry e : report.entries()) {
            entries.add(new Cell(blockLabel(e.block()) + ": " + e.concept(),
                    Optional.of(e.amount().amount()), "", e.amount().currency().getCurrencyCode() + " " + e.reference()));
        }
        add(rows, "tax.section.entries", entries);
        add(rows, "tax.section.checklist", checklist(report.checklist()));
        add(rows, "tax.section.warnings", warnings(report.warnings()));
        return new TabularExport(List.of(messages.get("tax.export.section"), messages.get("tax.export.item"),
                messages.get("tax.export.value"), messages.get("tax.export.note")), rows);
    }

    private void add(List<List<String>> rows, String sectionKey, List<Cell> cells) {
        String section = messages.get(sectionKey);
        for (Cell cell : cells) {
            rows.add(List.of(section, cell.label(), cell.amount().map(BigDecimal::toPlainString).orElse(cell.text()),
                    cell.note()));
        }
    }

    // ---------------------------------------------------------------------------------------------------- helpers

    private Cell total(String key, BigDecimal amount) {
        return new Cell(messages.get(key), Optional.of(amount), "", "");
    }

    private Cell heading(String key) {
        return new Cell(messages.get(key), Optional.empty(), "", "");
    }

    private Cell unavailable() {
        return new Cell(messages.get("tax.section.unavailable"), Optional.empty(), "", "");
    }

    private String display(Cell cell) {
        return cell.amount().map(this::money).orElse(cell.text());
    }

    private String money(BigDecimal pesos) {
        return formats.money(new Money(pesos.setScale(0, RoundingMode.HALF_UP), COP));
    }

    private Optional<String> accountLabel(String id) {
        try {
            return accountLabels.apply(UUID.fromString(id));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    /** What to type for an entry block (one sentence). */
    public String blockHint(TaxEntryBlock block) {
        return text("tax.blockHint.", camel(block.name()));
    }

    /** The label of an entry block. */
    public String blockLabel(TaxEntryBlock block) {
        return text("tax.block.", camel(block.name()));
    }

    /** The label of a parameter status. */
    public String statusLabel(ParameterStatus status) {
        return text("tax.status.", camel(status.name()));
    }

    private String text(String prefix, String suffix) {
        return messages.get(prefix + suffix);
    }

    /** CONSTANT_NAME to constantName: the style of the message keys. */
    private static String camel(String constant) {
        StringBuilder out = new StringBuilder();
        boolean upper = false;
        for (char c : constant.toLowerCase(java.util.Locale.ROOT).toCharArray()) {
            if (c == '_') {
                upper = true;
            } else {
                out.append(upper ? Character.toUpperCase(c) : c);
                upper = false;
            }
        }
        return out.toString();
    }

    private String status(ParameterStatus status) {
        return statusLabel(status);
    }
}
