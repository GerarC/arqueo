package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.controller;

import java.util.function.Consumer;
import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.uikit.component.atom.ConclusionLabel;
import java.util.Optional;
import java.util.function.BiConsumer;
import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.controller.component.ProfileCharts;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.controller.component.ProfileTiles;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.mapper.ProfileMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.model.View;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.presenter.GetFinancialProfilePresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.viewmodel.ProfileVm;
import io.github.gerarc.arqueo.uikit.component.template.ReportPage;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.MoneyFormat;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.uikit.component.atom.EmptyState;
import io.github.gerarc.arqueo.uikit.component.molecule.Card;
import io.github.gerarc.arqueo.uikit.component.molecule.ResponsiveGrid;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;

import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.utils.constants.ProfileControllerConstants.GAP;

/**
 * The Profile view: how the person is doing. Income, spending, savings rate, financial costs, net worth over time,
 * liquidity and debt. Its root is a scroll pane; the logic lives in the presenter.
 */
public final class ProfileController implements View {

    private final Messages messages;
    private final CodeMessages codes;
    private final ProfileTiles tiles;
    private final ProfileCharts charts;
    private final ProfileMapper mapper;
    private final GetFinancialProfilePresenter presenter;
    private final BiConsumer<Optional<UUID>, DateRange> openCategory;
    private DateRange period;
    private final ReportPage page = new ReportPage();

    public ProfileController(Messages messages, DisplayFormats formats, ProfileMapper mapper,
            GetFinancialProfilePresenter presenter, BiConsumer<Optional<UUID>, DateRange> openCategory,
            Consumer<FlowKind> openKind) {
        this.openCategory = openCategory;
        this.messages = messages;
        this.codes = new CodeMessages(messages);
        MoneyFormat money = new MoneyFormat(formats);
        this.tiles = new ProfileTiles(messages, formats, money, openKind);
        this.charts = new ProfileCharts(messages, formats, money);
        this.mapper = mapper;
        this.presenter = presenter;
        page.showPlaceholder(new EmptyState(messages.get("summary.noCurrency")));
    }

    public ScrollPane root() {
        return page.root();
    }

    /** Connects to the presenter and shows its last answer again. */
    public void start() {
        presenter.attach(this, mapper);
    }

    /** Loads the profile of the currency (null: none chosen), range and accounts. */
    public void load(Currency currency, DateRange range, Set<UUID> accounts) {
        period = range;
        presenter.load(currency, range, accounts);
    }

    @Override
    public void showLoading() {
        page.showLoading(messages.get("app.loading"));
    }

    @Override
    public void showNoCurrency() {
        page.showPlaceholder(new EmptyState(messages.get("summary.noCurrency")));
    }

    @Override
    public void showError(ErrorVm error) {
        String text = codes.describe(error.code(), error.params());
        page.showError(messages.get("profile.loadError", text));
    }

    @Override
    public void showProfile(ProfileVm profile) {
        page.ready();
        if (profile.empty()) {
            page.content().getChildren().setAll(new EmptyState(messages.get("profile.empty")));
            return;
        }
        List<Node> nodes = new ArrayList<>();
        if (profile.runwayMonths() != null) {
            nodes.add(new ConclusionLabel(messages.get("profile.conclusion.runway",
                    String.valueOf(Math.round(Math.floor(profile.runwayMonths()))))));
        }
        nodes.add(tiles.flow(profile));
        nodes.add(tiles.position(profile));

        ResponsiveGrid grid = new ResponsiveGrid(440, GAP);
        grid.maxColumnsProperty().set(2);
        if (!profile.categories().isEmpty()) {
            grid.getChildren().add(new Card(messages.get("profile.card.categories"), charts.categories(profile, category -> openCategory.accept(category, period))));
        }
        if (!profile.worth().isEmpty()) {
            grid.getChildren().add(new Card(messages.get("profile.card.netWorth"), charts.netWorth(profile)));
        }
        if (!grid.getChildren().isEmpty()) {
            nodes.add(grid);
        }
        nodes.add(tiles.costs(profile));

        Label note = new MutedLabel(messages.get("profile.note"));
        note.setWrapText(true);
        nodes.add(note);
        page.content().getChildren().setAll(nodes);
    }
}
