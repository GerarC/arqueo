package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.controller.component;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.model.SectionVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.viewmodel.PortfolioVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.MoneyFormat;
import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.uikit.component.molecule.TabbedPane;
import javafx.scene.Node;
import javafx.scene.layout.VBox;

import java.util.Currency;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.utils.constants.PortfolioControllerConstants.*;

/** The positions in tabs: all together, then one tab per kind with its value and gain above its table. */
public final class HoldingsSections {

    private final Messages messages;
    private final DisplayFormats formats;
    private final MoneyFormat money;
    private final HoldingsTable table;

    public HoldingsSections(Messages messages, DisplayFormats formats, MoneyFormat money, HoldingsTable table) {
        this.messages = messages;
        this.formats = formats;
        this.money = money;
        this.table = table;
    }

    public Node build(PortfolioVm portfolio) {
        TabbedPane tabs = new TabbedPane();
        tabs.tab(messages.get("portfolio.tab.all"), table.build(portfolio));
        for (SectionVm section : portfolio.sections()) {
            tabs.tab(section.title(), new VBox(GAP, new MutedLabel(summary(section, portfolio.currency())),
                    table.build(portfolio.currency(), section.holdings())));
        }
        return tabs;
    }

    /** The value of the kind and, when it has one, its gain with the percentage. */
    private String summary(SectionVm section, Currency currency) {
        String value = money.format(section.value(), currency);
        if (section.gain() == null) {
            return messages.get("portfolio.section.valueOnly", value);
        }
        String gain = money.format(section.gain(), currency);
        return messages.get("portfolio.section.summary", value, section.gainPercent() == null ? gain
                : gain + " (" + HoldingsTable.percent(formats, section.gainPercent()) + ")");
    }
}
