package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.mapper;

import io.github.gerarc.arqueo.domain.analytics.model.ProjectionPoint;
import io.github.gerarc.arqueo.domain.analytics.model.RecurringPayment;
import io.github.gerarc.arqueo.domain.analytics.model.RecurringReport;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.viewmodel.RecurringVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.viewmodel.RecurringVm.PaymentVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.viewmodel.RecurringVm.PointVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.viewmodel.RecurringVm.ProjectionVm;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

/** Turns a recurring report into the view model of the Recurring view. */
public final class RecurringMapper {

    /** The horizons the user can choose, in days. */
    public static final List<Integer> HORIZONS = List.of(30, 60, 90);

    private final Messages messages;
    private final DisplayFormats formats;

    public RecurringMapper(Messages messages, DisplayFormats formats) {
        this.messages = messages;
        this.formats = formats;
    }

    public RecurringVm map(RecurringReport report) {
        List<PaymentVm> payments = report.payments().stream().map(this::payment).toList();
        List<ProjectionVm> projections = HORIZONS.stream().map(days -> projection(report, days)).toList();
        return new RecurringVm(report.currency(), payments.isEmpty(), payments, report.startingBalance().amount(),
                projections);
    }

    private PaymentVm payment(RecurringPayment payment) {
        String cadence = payment.cadenceDays() > 0 ? messages.get("recurring.cadence", payment.cadenceDays()) : "-";
        return new PaymentVm(payment.description(), payment.occurrences(), formats.date(payment.first()),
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
