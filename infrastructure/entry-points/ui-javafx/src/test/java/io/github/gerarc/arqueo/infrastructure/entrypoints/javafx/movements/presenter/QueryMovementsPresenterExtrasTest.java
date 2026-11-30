package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.presenter;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.gerarc.arqueo.domain.movement.api.QueryMovementsServicePort;
import io.github.gerarc.arqueo.domain.movement.model.MovementList;
import io.github.gerarc.arqueo.domain.movement.model.MovementQuery;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.model.MovementExtras;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.SupportedLanguage;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.mapper.MovementRowMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.model.View;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.viewmodel.MovementsVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class QueryMovementsPresenterExtrasTest {

    private static final class NoopView implements View {
        @Override
        public void showLoading() {
        }

        @Override
        public void showMovements(MovementsVm movements) {
        }

        @Override
        public void showError(ErrorVm error) {
        }
    }

    @Test
    void globalFilterWithExtrasQueriesAgainAndPassesTheExtrasToTheService() {
        List<MovementQuery> queries = new ArrayList<>();
        QueryMovementsServicePort service = query -> {
            queries.add(query);
            return new MovementList(List.of(), false);
        };
        QueryMovementsPresenter presenter = new QueryMovementsPresenter(service, Runnable::run, Runnable::run);
        presenter.attach(new NoopView(), new MovementRowMapper(new Messages(SupportedLanguage.ENGLISH),
                new DisplayFormats(Locale.US)));
        presenter.open(2025, Optional.empty());

        presenter.setGlobalFilter("", null, new MovementExtras(Set.of(TransactionType.PURCHASE),
                Optional.of(new BigDecimal("10")), Optional.empty(), true, false));

        assertThat(queries).hasSize(2);
        MovementQuery asked = queries.get(queries.size() - 1);
        assertThat(asked.filter().types()).containsExactly(TransactionType.PURCHASE);
        assertThat(asked.filter().minAmount()).contains(new BigDecimal("10"));
        assertThat(asked.filter().excludeInternal()).isTrue();
    }

    @Test
    void exportRequestIsEmptyBeforeTheFirstOpenAndPresentAfterIt() {
        QueryMovementsServicePort service = query -> new MovementList(List.of(), false);
        QueryMovementsPresenter presenter = new QueryMovementsPresenter(service, Runnable::run, Runnable::run);
        presenter.attach(new NoopView(), new MovementRowMapper(new Messages(SupportedLanguage.ENGLISH),
                new DisplayFormats(Locale.US)));

        assertThat(presenter.exportRequest()).isEmpty();

        presenter.open(2025, Optional.empty());

        assertThat(presenter.exportRequest()).hasValueSatisfying(request -> {
            assertThat(request.query().range().from().getYear()).isEqualTo(2025);
            assertThat(request.scope()).isEmpty();
        });
    }
}
