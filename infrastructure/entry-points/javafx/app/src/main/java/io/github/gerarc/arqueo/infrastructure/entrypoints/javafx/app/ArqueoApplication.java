package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.workbench.controller.WorkbenchUiModule;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.workbench.model.WorkbenchState;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.workbench.presenter.WorkbenchPresenters;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfPasswordProvider;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.secrets.pdfpassword.adapter.ChainedPdfPasswordProvider;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.ArqueoComposition;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.FxPasswordPrompter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.AppDataDirectory;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.PluginThemes;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.ThemePreference;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.DemoDatabase;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.model.DashboardFilter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.KitTextBindings;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.SupportedLanguage;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.AccountNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.InstitutionNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.YearNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.presenter.SelectionState;
import io.github.gerarc.arqueo.uikit.theme.Theme;
import io.github.gerarc.arqueo.uikit.theme.ThemeManager;
import io.github.gerarc.arqueo.uikit.util.async.FxExecutors;
import io.github.gerarc.arqueo.uikit.util.snapshot.SceneSnapshots;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.utils.constants.ArqueoApplicationConstants.*;

/**
 * The JavaFX application: applies the theme, builds the object graph, shows the window and keeps the
 * state that must survive a language change (the language itself, the presenters and the selection).
 */
public final class ArqueoApplication extends Application {

    private final System.Logger log = System.getLogger(ArqueoApplication.class.getName());
    private final FxExecutors executors = new FxExecutors("arqueo-background");
    private final CompletableFuture<Void> firstLayout = new CompletableFuture<>();
    private final SelectionState selection = new SelectionState();
    private final DashboardFilter filter = new DashboardFilter(Clock.systemDefaultZone());
    private WorkbenchState workbenchState;

    private LaunchOptions options;
    private Optional<ScreenshotRequest> screenshot = Optional.empty();
    private Stage settingsStage;
    private ArqueoComposition composition;
    private Stage stage;
    private SupportedLanguage language;
    private MainWindow window;
    private Presenters presenters;
    private volatile RuntimeException initFailure;

    /**
     * Opens the database and starts the kernel while the toolkit is still starting: the launcher thread is idle until
     * {@link #start}, and none of this needs the UI thread.
     */
    @Override
    public void init() {
        try {
            options = LaunchOptions.parse(getParameters().getRaw());
            language = options.language().orElseGet(SupportedLanguage::fromSystem);
            Path database = options.demo()
                    ? DemoDatabase.createSeeded()
                    : options.database().orElseGet(AppDataDirectory::forCurrentSystem);
            // The chain remembers passwords that worked during this session and asks in a dialog.
            PdfPasswordProvider passwords = ChainedPdfPasswordProvider.fromEnvironment(
                    new FxPasswordPrompter(() -> stage, () -> new Messages(language)));
            composition = new ArqueoComposition(database, passwords, !options.demo() || options.pluginDev().isPresent(),
                    options.pluginDev().map(io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.DevPluginFolder::new));
        } catch (RuntimeException e) {
            initFailure = e;
        }
    }

    @Override
    public void start(Stage primaryStage) {
        Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            log.log(System.Logger.Level.ERROR, "Uncaught exception in thread " + thread.getName(), error);
            if (previous != null) {
                previous.uncaughtException(thread, error);
            }
        });
        try {
            log.log(System.Logger.Level.INFO, "Log directory: {0}", AppDataDirectory.logDirectoryForCurrentSystem());
            if (initFailure != null) {
                throw initFailure;
            }
            presenters = Presenters.create(composition, executors.background(), executors.writer(), executors.ui());
            workbenchState = new WorkbenchState(selection, filter,
                    WorkbenchPresenters.create(composition, executors.background(), executors.writer(), executors.ui()));
            PluginThemes.sync(composition.pluginThemes());
            ArqueoComposition started = composition;
            started.addPluginListener(() -> javafx.application.Platform.runLater(
                    () -> PluginThemes.sync(started.pluginThemes())));

            screenshot = ScreenshotRequest.fromEnvironment();
            ThemeManager.instance().select(
                    screenshot.flatMap(ScreenshotRequest::theme).orElseGet(() -> new ThemePreference().load()));
            Theme.apply(this);
            stage = primaryStage;
            // No native title bar: the window draws its own (the style cannot change after the first show).
            stage.initStyle(StageStyle.UNDECORATED);
            stage.setMinWidth(MIN_WIDTH);
            stage.setMinHeight(MIN_HEIGHT);
            window = buildWindow();
            Scene scene = new Scene(window.root(), WIDTH, HEIGHT);
            Theme.apply(scene);
            scene.getStylesheets().add(Objects.requireNonNull(
                    getClass().getResource("arqueo.css"), "arqueo.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle(window.windowTitle(options.demo()));
            stage.show();
            log.log(System.Logger.Level.INFO, "Window shown");
            window.loadNavigation();
            composition.announceStarted();
            if (screenshot.isPresent()) {
                runScreenshot(screenshot.get());
            } else if (options.checkStartup()) {
                runStartupCheck();
            }
        } catch (RuntimeException e) {
            fail(e);
        }
    }

    @Override
    public void stop() {
        log.log(System.Logger.Level.INFO, "Arqueo shutting down");
        if (composition != null) {
            try {
                composition.announceClosing();
            } catch (RuntimeException e) {
                log.log(System.Logger.Level.WARNING, "A plugin failed while closing", e);
            }
        }
        executors.close();
    }

    // -------------------------------------------------------------------------------- state

    private WorkbenchUiModule workbench() {
        return window.module(WorkbenchUiModule.class).orElseThrow();
    }

    private MainWindow buildWindow() {
        Messages messages = new Messages(language);
        KitTextBindings.install(messages);
        DisplayFormats formats = DisplayFormats.forLanguage(language, Locale.getDefault());
        return new MainWindow(messages, formats, options.demo(), language, this::switchLanguage, presenters,
                java.util.Map.of(WorkbenchState.class, workbenchState), stage);
    }

    /** Rebuilds the whole window in the new language and gives it the state it already had. */
    private void switchLanguage(SupportedLanguage chosen) {
        language = chosen;
        window = buildWindow();
        stage.getScene().setRoot(window.root());
        stage.setTitle(window.windowTitle(options.demo()));
    }

    // ---------------------------------------------------------------- developer screenshot

    /**
     * Selects the first year, institution and account, shows the requested view, waits for the data to load and for
     * the layout to settle, saves the window as a PNG and exits (see {@link ScreenshotRequest}).
     */
    private void runScreenshot(ScreenshotRequest request) {
        applyRequestedSize();
        Executor settled = CompletableFuture.delayedExecutor(SCREENSHOT_SETTLE_MILLIS, TimeUnit.MILLISECONDS,
                executors.ui());
        workbench().navigationLoaded()
                .thenComposeAsync(ignored -> "year".equals(System.getenv("ARQUEO_SCOPE"))
                        ? selectFirstYear() : selectFirstYearAndAccount(), executors.ui())
                .thenRunAsync(() -> {
                    if (System.getenv("ARQUEO_CLEAR_FILTERS") != null) {
                        workbench().clearAllFilters();
                    }
                    window.selectView(request.view());
                    if (System.getenv("ARQUEO_PLUGIN_VIEW") != null) {
                        window.selectPluginView(System.getenv("ARQUEO_PLUGIN_VIEW"));
                    }
                }, executors.ui())
                .thenRunAsync(() -> { }, settled)
                .thenRunAsync(() -> {
                    if (System.getenv("ARQUEO_INSPECT") != null) {
                        workbench().selectFirstMovement();
                    }
                    if ("settings".equalsIgnoreCase(System.getenv("ARQUEO_WINDOW"))) {
                        var settings = window.module(io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.settings.controller.SettingsUiModule.class)
                                .orElseThrow();
                        settings.open();
                        settingsStage = settings.stage();
                    }
                }, executors.ui())
                .thenRunAsync(() -> { }, settled)
                .thenRunAsync(() -> saveScreenshot(request), executors.ui())
                .orTimeout(CHECK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .whenComplete((ignored, error) -> {
                    if (error != null) {
                        System.err.println("Screenshot failed: " + error);
                        System.exit(1);
                    }
                    System.exit(0);
                });
    }

    /** {@code ARQUEO_SIZE=1600x1200} makes the screenshot window that size, to see content below the fold. */
    private void applyRequestedSize() {
        String size = System.getenv("ARQUEO_SIZE");
        if (size == null || !size.matches("\\d+x\\d+")) {
            return;
        }
        String[] parts = size.split("x");
        stage.setWidth(Double.parseDouble(parts[0]));
        stage.setHeight(Double.parseDouble(parts[1]));
    }

    private void saveScreenshot(ScreenshotRequest request) {
        try {
            SceneSnapshots.save((settingsStage != null ? settingsStage : stage).getScene(), request.file());
            System.out.println("Screenshot saved.");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // ------------------------------------------------------------------- --check-startup

    /**
     * Waits for the first layout pulse and the navigation, then selects the first year, its first institution and that institution's first account,
     * waits for their overview and movements, and exits with 0 (or 1 with a message when anything fails).
     */
    private void runStartupCheck() {
        AnimationTimer pulse = new AnimationTimer() {
            @Override
            public void handle(long now) {
                stop();
                firstLayout.complete(null);
            }
        };
        pulse.start();
        CompletableFuture.allOf(firstLayout, workbench().navigationLoaded())
                .thenComposeAsync(ignored -> selectFirstYearAndAccount(), executors.ui())
                .thenComposeAsync(ignored -> checkImport(), executors.ui())
                .orTimeout(CHECK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .whenComplete((ignored, error) -> {
                    if (error != null) {
                        System.err.println("Startup check failed: " + error);
                        System.exit(1);
                    }
                    System.out.println("Startup check passed: window shown, navigation loaded, first year, "
                            + "its first institution (filtered overview and movements) and that institution's first account selected, overview and movements loaded, documents and balance chart loaded, import flow exercised.");
                    System.exit(0);
                });
    }

    /** Developer screenshots only: selects the first year, so the views cover all its accounts. */
    private CompletableFuture<Void> selectFirstYear() {
        return workbench().firstYear().map(year -> workbench().selectAndAwait(year).<Void>thenApply(ignored -> null))
                .orElseGet(() -> CompletableFuture.completedFuture(null));
    }

    /** Runs on the FX thread. An empty database has nothing to select and passes with a note. */
    private CompletableFuture<Void> selectFirstYearAndAccount() {
        Optional<YearNode> year = workbench().firstYear();
        if (year.isEmpty()) {
            System.out.println("Startup check note: the database has no years to select.");
            return CompletableFuture.completedFuture(null);
        }
        return workbench().selectAndAwait(year.get()).thenComposeAsync(ignored -> {
            Optional<InstitutionNode> institution = workbench().firstInstitution(year.get().year());
            if (institution.isEmpty()) {
                return CompletableFuture.failedFuture(new IllegalStateException("The first year has no institution"));
            }
            return workbench().selectAndAwait(institution.get()).thenComposeAsync(answered -> {
                Optional<AccountNode> account = workbench().firstAccount(year.get().year(),
                        institution.get().institutionCode());
                if (account.isEmpty()) {
                    return CompletableFuture.failedFuture(
                            new IllegalStateException("The first institution has no account"));
                }
                return workbench().selectAndAwait(account.get())
                        .thenComposeAsync(done -> workbench().checkAccountTabs(), executors.ui());
            }, executors.ui());
        }, executors.ui());
    }

    /**
     * Runs on the FX thread. The import check writes a rejected-document row for its synthetic file, so it only runs
     * on the temporary demo database and never on the user's own.
     */
    private CompletableFuture<Void> checkImport() {
        if (!options.demo()) {
            System.out.println("Startup check note: the import check runs only with --demo (it would write to "
                    + "the real database).");
            return CompletableFuture.completedFuture(null);
        }
        return ImportStartupCheck.run(window, new Messages(language));
    }

    private void fail(Throwable error) {
        log.log(System.Logger.Level.ERROR, "Arqueo could not start", error);
        System.err.println("Arqueo could not start: " + error);
        Platform.exit();
        System.exit(1);
    }
}
