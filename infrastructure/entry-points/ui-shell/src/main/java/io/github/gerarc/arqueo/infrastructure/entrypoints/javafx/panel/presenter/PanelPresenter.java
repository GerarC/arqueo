package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.panel.presenter;

import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataRows;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.BoundWidget;

import java.util.Currency;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * What the panel needs from the application.
 *
 * @param pluginWidgets the widgets the running plugins contribute
 * @param data          answers the queries of the widgets of Arqueo itself, with the scopes they need
 * @param currency      the currency those widgets show
 */
public record PanelPresenter(Supplier<List<BoundWidget>> pluginWidgets, Function<DataQuery, DataRows> data,
        Supplier<Currency> currency) {
}
