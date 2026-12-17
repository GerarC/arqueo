package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.controller.component;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.model.SectionVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.viewmodel.PortfolioVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.utils.constants.PortfolioControllerConstants;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.MoneyFormat;
import io.github.gerarc.arqueo.uikit.component.molecule.ChartLegend;
import io.github.gerarc.arqueo.uikit.util.tooltip.QuickTooltip;
import io.github.gerarc.arqueo.uikit.component.organism.utils.SeriesStyle;
import javafx.scene.Node;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.utils.constants.PortfolioControllerConstants.*;

/** One bar split by kind of position (shares, funds, cash), with the value of each kind under it. */
public final class DistributionBar {

    private final DisplayFormats formats;
    private final MoneyFormat money;

    public DistributionBar(Messages messages, DisplayFormats formats, MoneyFormat money) {
        this.formats = formats;
        this.money = money;
    }

    public Node build(PortfolioVm portfolio) {
        GridPane bar = new GridPane();
        ChartLegend legend = new ChartLegend();
        List<SectionVm> sections = portfolio.sections();
        int column = 0;
        double[] widths = widths(portfolio);
        for (int i = 0; i < sections.size(); i++) {
            SectionVm section = sections.get(i);
            if (widths[i] <= 0) {
                continue;
            }
            ColumnConstraints constraints = new ColumnConstraints();
            constraints.setPercentWidth(widths[i]);
            bar.getColumnConstraints().add(constraints);
            Region segment = new Region();
            segment.getStyleClass().addAll(SeriesStyle.classes(null, i));
            segment.setMinHeight(BAR_HEIGHT);
            segment.setStyle("-fx-background-radius: " + BAR_RADIUS + ";");
            QuickTooltip.install(segment, section.title() + "  " + money.format(section.value(), portfolio.currency()));
            bar.add(segment, column++, 0);
        }
        legend.setEntries(sections.stream()
                .map(s -> s.title() + "  " + money.format(s.value(), portfolio.currency())).toList(),
                java.util.stream.IntStream.range(0, sections.size()).mapToObj(i -> SeriesStyle.classes(null, i))
                        .toList());
        bar.setHgap(2);
        return new VBox(GAP, bar, legend);
    }

    /**
     * The width of each segment in percent (0 for a kind with nothing). A kind with a small share is drawn at least
     * {@value PortfolioControllerConstants#MIN_SEGMENT_PERCENT} percent wide and the others give way, so it can be seen.
     */
    private static double[] widths(PortfolioVm portfolio) {
        List<SectionVm> sections = portfolio.sections();
        double[] widths = new double[sections.size()];
        if (portfolio.total().signum() <= 0) {
            return widths;
        }
        double raised = 0;
        double rest = 0;
        for (int i = 0; i < widths.length; i++) {
            SectionVm section = sections.get(i);
            if (section.value().signum() <= 0) {
                continue;
            }
            widths[i] = section.value().multiply(BigDecimal.valueOf(100))
                    .divide(portfolio.total(), MathContext.DECIMAL64).doubleValue();
            if (widths[i] < MIN_SEGMENT_PERCENT) {
                widths[i] = MIN_SEGMENT_PERCENT;
                raised += MIN_SEGMENT_PERCENT;
            } else {
                rest += widths[i];
            }
        }
        double scale = rest <= 0 ? 1 : (100 - raised) / rest;
        for (int i = 0; i < widths.length; i++) {
            if (widths[i] > MIN_SEGMENT_PERCENT) {
                widths[i] *= scale;
            }
        }
        return widths;
    }
}
