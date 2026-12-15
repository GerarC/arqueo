package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.mapper.CategoryNames;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.mapper.ClassificationErrors;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.mapper.ClassificationMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.presenter.ClassificationPresenters;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.stage.Stage;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * What the tabs of the classification window share: the services and the window-level actions.
 *
 * @param onError          shows an error in the window's banner
 * @param changed          a rule, category or classification changed: refresh this window and the dashboard
 * @param clearError       clears the banner
 * @param reloadCategories reloads the categories and their names
 * @param ensureOpen       opens the window (and loads it) when it is not showing
 * @param dashboard        tells the dashboard to reload
 * @param toast            shows a toast in the window
 * @param window           the window's stage, for dialogs that need an owner
 */
public record ClassificationTabContext(Messages messages, ClassificationPresenters presenters,
        ClassificationMapper mapper, ClassificationErrors errors, CategoryNames names, Consumer<ErrorVm> onError,
        Runnable changed, Runnable clearError, Runnable reloadCategories, Runnable ensureOpen, Runnable dashboard,
        BiConsumer<String, Tone> toast, Supplier<Stage> window) {
}
