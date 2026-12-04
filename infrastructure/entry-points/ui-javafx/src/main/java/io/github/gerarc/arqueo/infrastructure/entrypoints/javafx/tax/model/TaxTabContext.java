package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.mapper.TaxMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.presenter.TaxPresenter;

import java.util.function.Consumer;
import java.util.function.IntSupplier;

/** What every tab of the tax window needs: texts, mapping, the presenter, the chosen year and the window callbacks. */
public record TaxTabContext(Messages messages, TaxMapper mapper, TaxPresenter presenter, IntSupplier year,
        Runnable reload, Consumer<ErrorVm> onError, Consumer<String> warn, Consumer<String> success) {
}
