package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.viewmodel;

import java.time.LocalDate;
import java.util.Currency;
import java.util.List;

/**
 * What the Behaviour view shows for one currency and range.
 *
 * @param currency        the currency of the ledger
 * @param empty           whether there is no expense in the range
 * @param weekdays        the seven days of the week, Monday first
 * @param firstFortnight  spent from the 1st to the 15th of each month
 * @param secondFortnight spent from the 16th to the end of each month
 * @param totalSpent      everything spent in the range
 * @param years           one calendar per year that has expenses, newest first
 */
public record BehaviourVm(Currency currency, boolean empty, List<WeekdayVm> weekdays, double firstFortnight,
        double secondFortnight, double totalSpent, List<YearVm> years) {

    /** One day of the week: its name, what was spent and how many expenses. */
    public record WeekdayVm(String label, double spent, int count) {
    }

    /** The calendar of one year. */
    public record YearVm(int year, List<HeatCellVm> cells) {
    }

    /** One day of a calendar: its colour step (1 to 4) and the tooltip text. */
    public record HeatCellVm(LocalDate date, int level, String tooltip) {
    }
}
