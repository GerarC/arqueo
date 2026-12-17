package io.github.gerarc.arqueo.uikit.component.molecule.utils.constants;

import io.github.gerarc.arqueo.uikit.component.molecule.DateRangePicker;
import javafx.css.PseudoClass;

/** Constants of {@link DateRangePicker}. */
public final class DateRangePickerConstants {

    private DateRangePickerConstants() {
    }

    public static final String STYLE_CLASS = "uk-date-range";
    public static final String ROW_CLASS = "uk-date-range-row";
    public static final String MESSAGE_CLASS = "uk-text-caption";
    public static final double CLEAR_ICON_SIZE = 14;
    /** Characters shown in each date field (a date such as 01/31/2026 takes ten). */
    public static final int PICKER_COLUMNS = 9;
    public static final PseudoClass INVALID = PseudoClass.getPseudoClass("invalid");
}
