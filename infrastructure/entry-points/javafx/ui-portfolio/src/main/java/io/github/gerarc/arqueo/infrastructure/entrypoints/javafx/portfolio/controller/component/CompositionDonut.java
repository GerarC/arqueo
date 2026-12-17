package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.controller.component;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.model.HoldingVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.model.SectionVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.viewmodel.PortfolioVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.MoneyFormat;
import io.github.gerarc.arqueo.uikit.component.organism.DonutChart;
import io.github.gerarc.arqueo.uikit.component.organism.model.DonutSlice;
import io.github.gerarc.arqueo.uikit.component.organism.utils.SeriesStyle;
import javafx.scene.Node;

import java.util.ArrayList;
import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.utils.constants.PortfolioControllerConstants.SHADE_STEP;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.utils.constants.PortfolioControllerConstants.SHADE_FLOOR;

/**
 * A ring with one slice per position, sized by its share of the portfolio. A slice has the colour of its kind, the same
 * the distribution bar next to it gives that kind, and the positions of one kind are softer shades of it, so a colour
 * always means the same thing on this screen.
 */
public final class CompositionDonut {

    private final Messages messages;
    private final DisplayFormats formats;
    private final MoneyFormat money;

    public CompositionDonut(Messages messages, DisplayFormats formats, MoneyFormat money) {
        this.messages = messages;
        this.formats = formats;
        this.money = money;
    }

    public Node build(PortfolioVm portfolio) {
        List<DonutSlice> slices = new ArrayList<>();
        List<SectionVm> sections = portfolio.sections();
        for (int kind = 0; kind < sections.size(); kind++) {
            List<String> style = List.of(SeriesStyle.classes(null, kind));
            double shade = 1;
            for (HoldingVm holding : sections.get(kind).holdings()) {
                if (holding.share() == null || holding.share().signum() <= 0) {
                    continue;
                }
                String share = HoldingsTable.percent(formats, holding.share());
                slices.add(new DonutSlice(holding.label(), share, holding.label() + "  " + share,
                        holding.share().doubleValue(), style, shade));
                shade = Math.max(SHADE_FLOOR, shade - SHADE_STEP);
            }
        }
        DonutChart donut = new DonutChart();
        donut.setEmptyText(messages.get("portfolio.empty"));
        donut.setSlices(slices, money.format(portfolio.total(), portfolio.currency()),
                messages.get("portfolio.composition.total"));
        return donut;
    }
}
