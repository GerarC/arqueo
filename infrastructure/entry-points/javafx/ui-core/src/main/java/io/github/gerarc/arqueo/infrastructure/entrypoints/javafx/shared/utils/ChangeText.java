package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Optional;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.constants.ChangeTextConstants.LARGEST_RATIO;

/** Says in words how a figure moved: a percentage when it means something, the difference in money otherwise. */
public final class ChangeText {

    private final Messages messages;
    private final DisplayFormats formats;
    private final MoneyFormat money;

    public ChangeText(Messages messages, DisplayFormats formats) {
        this.messages = messages;
        this.formats = formats;
        this.money = new MoneyFormat(formats);
    }

    /** Empty when nothing changed. */
    public Optional<String> describe(BigDecimal current, BigDecimal previous, Currency currency) {
        BigDecimal difference = current.subtract(previous);
        if (difference.signum() == 0) {
            return Optional.empty();
        }
        boolean up = difference.signum() > 0;
        // A percentage over a change of sign, or over a base that is almost nothing, says nothing.
        double ratio = previous.signum() == 0 || current.signum() * previous.signum() < 0 ? Double.NaN
                : Math.abs(difference.doubleValue() / previous.doubleValue());
        String amount = Double.isNaN(ratio) || ratio > LARGEST_RATIO
                ? money.compact(difference.abs(), currency)
                : String.format(formats.formatLocale(), "%.0f %%", ratio * 100);
        return Optional.of(messages.get(up ? "change.more" : "change.less", amount));
    }
}
