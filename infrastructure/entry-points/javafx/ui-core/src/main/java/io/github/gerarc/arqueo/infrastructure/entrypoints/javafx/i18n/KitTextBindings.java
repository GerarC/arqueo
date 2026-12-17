package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n;

import io.github.gerarc.arqueo.uikit.util.text.KitText;
import io.github.gerarc.arqueo.uikit.util.text.KitTexts;

/** Gives the component kit its few own texts (close, loading, quick ranges...) in the language of the window. */
public final class KitTextBindings {

    private KitTextBindings() {
    }

    public static void install(Messages messages) {
        KitTexts.use(text -> switch (text) {
            case CLOSE -> messages.get("kit.close");
            case CLEAR -> messages.get("kit.clear");
            case CLEAR_SEARCH -> messages.get("kit.clearSearch");
            case LOADING -> messages.get("kit.loading");
            case SHOW_ALL -> messages.get("kit.showAll");
            case LEGEND_HINT -> messages.get("kit.legendHint");
            case LEGEND_HIDDEN -> messages.get("kit.legendHidden");
            case REQUIRED -> messages.get("kit.required");
            case RANGE_ORDER -> messages.get("kit.rangeOrder");
            case RANGE_PRESETS -> messages.get("kit.rangePresets");
            case THIS_MONTH -> messages.get("kit.thisMonth");
            case LAST_MONTH -> messages.get("kit.lastMonth");
            case THIS_YEAR -> messages.get("kit.thisYear");
            case LAST_30_DAYS -> messages.get("kit.last30Days");
            case LAST_YEAR -> messages.get("kit.lastYear");
            case DROP_REJECTED -> messages.get("kit.dropRejected");
            case OK -> messages.get("kit.ok");
            case SAVE -> messages.get("kit.save");
            case CANCEL -> messages.get("kit.cancel");
            case RESULTS -> messages.get("kit.results");
            case COPY_ROW -> messages.get("kit.copyRow");
            case ROWS -> messages.get("kit.rows");
            case RETRY -> messages.get("kit.retry");
            case EXPAND_ALL -> messages.get("kit.expandAll");
            case COLLAPSE_ALL -> messages.get("kit.collapseAll");
            case HEAT_LESS -> messages.get("kit.heatLess");
            case HEAT_MORE -> messages.get("kit.heatMore");
            case NO_DATA -> messages.get("kit.noData");
            case CHART_HINT -> messages.get("kit.chartHint");
        });
    }
}
