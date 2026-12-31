package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.mapper;

import io.github.gerarc.arqueo.uikit.theme.Tone;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.viewmodel.ChangeVm;
import io.github.gerarc.arqueo.domain.analytics.model.RecurringChange;
import io.github.gerarc.arqueo.domain.analytics.model.ProjectionPoint;
import io.github.gerarc.arqueo.domain.analytics.model.RecurringPayment;
import io.github.gerarc.arqueo.domain.analytics.model.RecurringReport;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.CategoryNames;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.model.PaymentVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.model.PointVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.model.ProjectionVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.viewmodel.RecurringVm;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.utils.constants.RecurringMapperConstants.HORIZONS;

/** Turns a recurring report into the view model of the Recurring view. */
public final class RecurringMapper {

    private final Messages messages;
    private final DisplayFormats formats;

    private final CategoryNames categoryNames;

    public RecurringMapper(Messages messages, DisplayFormats formats, CategoryNames categoryNames) {
        this.categoryNames = categoryNames;
        this.messages = messages;
        this.formats = formats;
    }

    public RecurringVm map(RecurringReport report) {
        List<PaymentVm> payments = report.payments().stream().map(this::payment).toList();
        List<ProjectionVm> projections = HORIZONS.stream().map(days -> projection(report, days)).toList();
        return new RecurringVm(report.currency(), payments.isEmpty() && report.changes().isEmpty(), payments,
                report.startingBalance().amount(), projections, report.changes().stream().map(this::change).toList());
    }

    private ChangeVm change(RecurringChange change) {
        String amount = formats.money(change.amount());
        String date = formats.date(change.date());
        return switch (change.kind()) {
            case PRICE_UP -> new ChangeVm(messages.get("recurring.change.priceUp"), Tone.WARNING, change.description(),
                    messages.get("recurring.change.priceUpFacts",
                            change.previous().map(formats::money).orElse(amount), amount, date));
            case NEW -> new ChangeVm(messages.get("recurring.change.new"), Tone.INFO, change.description(),
                    messages.get("recurring.change.newFacts", date, amount));
            case STOPPED -> new ChangeVm(messages.get("recurring.change.stopped"), Tone.NEUTRAL, change.description(),
                    messages.get("recurring.change.stoppedFacts", date, amount));
        };
    }

    private PaymentVm payment(RecurringPayment payment) {
        String cadence = payment.cadenceDays() > 0 ? messages.get("recurring.cadence", payment.cadenceDays()) : "-";
        return new PaymentVm(payment.description(), payment.categoryId(), categoryNames.text(payment.categoryId()),
                payment.occurrences(), formats.date(payment.first()),
                formats.date(payment.last()), payment.average().amount(), cadence);
    }

    private static ProjectionVm projection(RecurringReport report, int days) {
        List<ProjectionPoint> slice = report.projection().stream().limit(days).toList();
        List<PointVm> points = slice.stream()
                .map(point -> new PointVm(point.date(), point.balance().amount().doubleValue())).toList();
        BigDecimal minimum = slice.stream().map(point -> point.balance().amount()).min(Comparator.naturalOrder())
                .orElse(report.startingBalance().amount());
        int negativeDays = (int) slice.stream().filter(point -> point.balance().signum() < 0).count();
        return new ProjectionVm(days, points, minimum, negativeDays);
    }
}
