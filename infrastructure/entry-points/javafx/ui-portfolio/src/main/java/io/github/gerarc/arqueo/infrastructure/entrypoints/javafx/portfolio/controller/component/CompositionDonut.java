package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.controller.component;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.model.HoldingVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.viewmodel.PortfolioVm;
import io.github.gerarc.arqueo.uikit.component.molecule.ChartLegend;
import io.github.gerarc.arqueo.uikit.component.organism.utils.SeriesStyle;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;

import java.util.ArrayList;
import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.utils.constants.PortfolioControllerConstants.*;

/** A ring with one slice per position, sized by its share of the portfolio, and the list of what each slice is. */
public final class CompositionDonut {

    private final DisplayFormats formats;

    public CompositionDonut(Messages messages, DisplayFormats formats) {
        this.formats = formats;
    }

    public Node build(PortfolioVm portfolio) {
        Pane ring = new Pane();
        ring.setMinSize(DONUT_SIDE, DONUT_SIDE);
        ring.setPrefSize(DONUT_SIDE, DONUT_SIDE);
        ring.setMaxSize(DONUT_SIDE, DONUT_SIDE);
        List<HoldingVm> slices = portfolio.holdings().stream().filter(h -> h.share().signum() > 0).toList();
        List<String> names = new ArrayList<>();
        List<String[]> styles = new ArrayList<>();
        double start = START_ANGLE;
        for (int i = 0; i < slices.size(); i++) {
            HoldingVm holding = slices.get(i);
            String text = holding.label() + "  " + HoldingsTable.percent(formats, holding.share());
            double length = -FULL_CIRCLE * holding.share().doubleValue() / 100;
            Arc arc = new Arc(DONUT_SIDE / 2, DONUT_SIDE / 2, DONUT_RADIUS, DONUT_RADIUS, start, length);
            arc.setType(ArcType.OPEN);
            arc.setFill(Color.TRANSPARENT);
            arc.setStrokeWidth(DONUT_THICKNESS);
            arc.getStyleClass().addAll(SeriesStyle.classes(null, i));
            Tooltip.install(arc, new Tooltip(text));
            ring.getChildren().add(arc);
            start += length;
            names.add(text);
            styles.add(SeriesStyle.classes(null, i));
        }
        ChartLegend legend = new ChartLegend();
        legend.setVertical(true);
        // The kit asks for a very tall column by default; keep it as tall as the ring and wrap into a next column.
        legend.setPrefWrapLength(DONUT_SIDE);
        legend.setEntries(names, styles);
        HBox box = new HBox(GAP * 2, ring, legend);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }
}
