package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi;

import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiScope;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiSettingsSection;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiSettingsPage;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.SupportedLanguage;
import java.util.Optional;
import java.util.Map;
import java.util.List;
import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import javafx.stage.Window;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;

/** What a UI plugin can ask of the window it is shown in. The window implements it. */
public interface UiHost {

    /** The window dialogs should belong to (null before it is shown). */
    Window owner();

    /** Shows the state of the data in the health pill. */
    void health(int alerts, boolean severe);

    /** Sets, or clears with null, the badge of a menu entry. */
    void badge(String entry, String text);

    /** Runs an action another UI plugin offers (for example {@code transfers}). */
    void open(String action);

    /** Something every view shows may have changed (a rule, a transfer): read it all again. */
    void dataChanged();

    /** Statements were imported: every view that depends on what is stored reads it again. */
    void importFinished();

    /** Shows the detail of one movement in the inspector. */
    void inspect(UUID movementId, UUID accountId, LocalDate date);

    /** Goes to the movements of one month of the given kind. */
    void drillDown(YearMonth month, FlowKind kind);

    /** Lifts every limit of the tree and the dates: all accounts, the whole history. */
    void showAll();

    /** Goes to the movements of exactly these dates. */
    void drillDownDates(DateRange range);

    /** Goes to the movements of the current period with this description and category (empty: uncategorised). */
    void drillDownSeries(String description, Optional<UUID> category, FlowKind kind);

    /** Opens the unclassified movements, narrowed to those with this description. */
    void classify(String description);

    /** Goes to the movements of the current range of the given kind. */
    void drillDown(FlowKind kind);

    /** A service the window offers its UI plugins (the user-plugin runtime, the shortcut use cases). */
    /** Opens the movements of one category in a period; an empty category stands for the uncategorised ones. */
    void drillDownCategory(Optional<UUID> category, DateRange range);

    <T> T service(Class<T> type);

    /** The UI module of that class, when it is running in this window. */
    <T extends UiModule> Optional<T> module(Class<T> type);

    /** Everything a shortcut or a palette entry can run now, by action id: the window's own and those of the modules. */
    Map<String, Runnable> actions();

    /** The language of the window. */
    SupportedLanguage language();

    /** Asks for another language; the window is built again. */
    void chooseLanguage(SupportedLanguage language);

    /** The cards the modules add to the general tab of Settings. */
    List<UiSettingsSection> settingsSections();

    /** The tabs the modules add to Settings. */
    List<UiSettingsPage> settingsPages();

    /** Shows a short message that goes away by itself. */
    void toast(String text, Tone tone);

    /** The views of the user plugins changed: the menu lists them again. */
    void pluginViewsChanged();

    /** The scope of the views changed (the filters, the selection): the window loads what obeys it. */
    void scopeChanged(UiScope scope);

    /** The id of the view on screen (that of the plugin view when a user plugin's view is). */
    String viewId();

    /** Shows the view with that id, as if the user had chosen it in the menu. */
    void showView(String viewId);

    /** Folds the right panel. */
    void foldRightPanel();
}
