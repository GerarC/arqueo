package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.mapper;

import io.github.gerarc.arqueo.uikit.theme.Tone;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.viewmodel.CycleVm;
import io.github.gerarc.arqueo.domain.analytics.model.CardPaymentOutcome;
import io.github.gerarc.arqueo.domain.analytics.model.CardCycle;
import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.analytics.model.CardSnapshot;
import io.github.gerarc.arqueo.domain.analytics.model.DeferredPurchase;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.viewmodel.CardVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.viewmodel.FigureVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.viewmodel.PurchaseVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.viewmodel.UsageVm;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.utils.constants.CardsConstants.ABSENT;

/** Text for the cards screen; a figure nobody printed shows as a dash, never as zero. */
public final class CardsMapper {

    private final Messages messages;
    private final DisplayFormats formats;
    private final Function<Account, String> accountName;

    public CardsMapper(Messages messages, DisplayFormats formats, Function<Account, String> accountName) {
        this.messages = messages;
        this.formats = formats;
        this.accountName = accountName;
    }

    public CardVm card(CardSnapshot card) {
        List<FigureVm> figures = new ArrayList<>();
        figures.add(new FigureVm(messages.get("cards.minimum"), money(card.minimumPayment())));
        figures.add(new FigureVm(messages.get("cards.deferred"), money(card.deferred())));
        return new CardVm(accountName.apply(card.account()), messages.get("cards.cut", formats.date(card.cut())),
                card.dueDate().filter(date -> owesSomething(card))
                        .map(date -> messages.get("cards.dueDate", formats.date(date))),
                money(card.totalPayment()), card.currency().getCurrencyCode(), figures, usage(card),
                card.purchases().stream().map(this::purchase).toList(), card.detailsRead(),
                card.cycles().stream().map(this::cycle).toList());
    }

    /** How much of the limit is taken; only when the statement prints both the limit and what is left. */
    private Optional<UsageVm> usage(CardSnapshot card) {
        return card.creditLimit().filter(limit -> limit.amount().signum() > 0).flatMap(limit ->
                card.creditAvailable().map(available -> {
                    double used = 1 - available.amount().doubleValue() / limit.amount().doubleValue();
                    return new UsageVm(Math.max(0, Math.min(1, used)), messages.get("cards.available",
                            formats.money(available), formats.money(limit)));
                }));
    }

    private PurchaseVm purchase(DeferredPurchase purchase) {
        List<String> facts = new ArrayList<>();
        facts.add(formats.date(purchase.date()));
        purchase.installment().ifPresent(number -> purchase.installments()
                .ifPresent(total -> facts.add(messages.get("cards.instalment", number, total))));
        purchase.monthlyRate().ifPresent(rate -> facts.add(messages.get("cards.monthly", rate.toPlainString())));
        return new PurchaseVm(purchase.description(), String.join(" · ", facts), formats.money(purchase.pending()));
    }

    /** A card that asks for nothing has no date to remind of; a figure the statement does not print is not zero. */
    private static boolean owesSomething(CardSnapshot card) {
        return card.totalPayment().map(total -> total.amount().signum() > 0).orElse(true);
    }

    private CycleVm cycle(CardCycle cycle) {
        String paid = cycle.outcome() == CardPaymentOutcome.UNKNOWN ? ABSENT : formats.amount(cycle.paid());
        // The minimum is only worth a line when it is not simply everything that was asked.
        Optional<String> minimum = cycle.minimum()
                .filter(least -> least.amount().compareTo(cycle.asked().amount()) != 0)
                .map(least -> messages.get("cards.history.minimum", formats.amount(least)));
        return new CycleVm(formats.date(cycle.cut()),
                cycle.dueDate().map(date -> messages.get("cards.history.due", formats.date(date))),
                formats.amount(cycle.asked()), minimum, paid,
                cycle.interest().filter(money -> money.signum() != 0)
                        .map(money -> messages.get("cards.history.interest", formats.amount(money))),
                verdict(cycle.outcome()), tone(cycle.outcome()));
    }

    private String verdict(CardPaymentOutcome outcome) {
        return switch (outcome) {
            case FULL -> messages.get("cards.outcome.full");
            case PARTIAL -> messages.get("cards.outcome.partial");
            case MINIMUM -> messages.get("cards.outcome.minimum");
            case LATE -> messages.get("cards.outcome.late");
            case SHORT -> messages.get("cards.outcome.short");
            case NOTHING_DUE -> messages.get("cards.outcome.nothingDue");
            case NO_DUE_DATE -> messages.get("cards.outcome.noDueDate");
            case UNKNOWN -> messages.get("cards.outcome.unknown");
        };
    }

    private static Tone tone(CardPaymentOutcome outcome) {
        return switch (outcome) {
            case FULL -> Tone.SUCCESS;
            case PARTIAL, MINIMUM -> Tone.WARNING;
            case LATE, SHORT -> Tone.DANGER;
            case NOTHING_DUE, NO_DUE_DATE, UNKNOWN -> Tone.NEUTRAL;
        };
    }

    private String money(Optional<Money> money) {
        return money.map(formats::money).orElse(ABSENT);
    }
}
