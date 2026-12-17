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
            case THIS_YEAR -> messages.get("kit.thisYear");
            case LAST_30_DAYS -> messages.get("kit.last30Days");
            case LAST_YEAR -> messages.get("kit.lastYear");
            case DROP_REJECTED -> messages.get("kit.dropRejected");
        });
    }
}
