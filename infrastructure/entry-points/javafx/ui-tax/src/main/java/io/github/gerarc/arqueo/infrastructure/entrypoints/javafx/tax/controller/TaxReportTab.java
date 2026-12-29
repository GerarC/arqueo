package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.controller;

import io.github.gerarc.arqueo.domain.tax.model.TaxReport;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.model.TaxTabContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.viewmodel.TaxRowVm;
import io.github.gerarc.arqueo.uikit.component.organism.DataTable;
import io.github.gerarc.arqueo.uikit.component.organism.model.ColumnOption;

import java.util.List;

/** The read-only tabs of the tax window: filing, equity, income, simulation, checklist and warnings. */
final class TaxReportTab {

    private final TaxTabContext ctx;
    private final DataTable<TaxRowVm> filing = new DataTable<>();
    private final DataTable<TaxRowVm> equity = new DataTable<>();
    private final DataTable<TaxRowVm> income = new DataTable<>();
    private final DataTable<TaxRowVm> simulation = new DataTable<>();
    private final DataTable<TaxRowVm> checklist = new DataTable<>();
    private final DataTable<TaxRowVm> warnings = new DataTable<>();

    TaxReportTab(TaxTabContext ctx) {
        this.ctx = ctx;
        var m = ctx.messages();
        for (DataTable<TaxRowVm> rows : List.of(filing, equity, income, simulation)) {
            rows.column(m.get("tax.column.item"), TaxRowVm::label, ColumnOption.WRAP)
                    .column(m.get("tax.column.value"), TaxRowVm::value, ColumnOption.RIGHT, ColumnOption.MONO)
                    .column(m.get("tax.column.note"), TaxRowVm::note)
                    .placeholder(m.get("tax.empty"), "");
        }
        for (DataTable<TaxRowVm> rows : List.of(checklist, warnings)) {
            rows.column(m.get("tax.column.item"), TaxRowVm::label).placeholder(m.get("tax.empty"), "");
        }
    }

    DataTable<TaxRowVm> filing() {
        return filing;
    }

    DataTable<TaxRowVm> equity() {
        return equity;
    }

    DataTable<TaxRowVm> income() {
        return income;
    }

    DataTable<TaxRowVm> simulation() {
        return simulation;
    }

    DataTable<TaxRowVm> checklist() {
        return checklist;
    }

    DataTable<TaxRowVm> warnings() {
        return warnings;
    }

    void show(TaxReport loaded) {
        var mapper = ctx.mapper();
        filing.setItems(mapper.rows(mapper.filing(loaded)));
        equity.setItems(mapper.rows(mapper.equity(loaded.equity())));
        income.setItems(mapper.rows(mapper.income(loaded.income())));
        simulation.setItems(mapper.rows(mapper.simulation(loaded)));
        checklist.setItems(mapper.rows(mapper.checklist(loaded.checklist())));
        warnings.setItems(mapper.rows(mapper.warnings(loaded.warnings())));
    }
}
