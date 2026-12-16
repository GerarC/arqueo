package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiViewSlot;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/** The views one UI plugin shows in a window and how the window keeps them up to date. */
public interface UiModule {

    /** The views this module fills. */
    List<UiViewSlot> views();

    /** Connects the module to its data; called once the window is built. */
    void start();

    /** The global filter changed: read the data of the range, limited to the accounts (empty: every account). */
    void load(DateRange range, Set<UUID> accounts);

    /** Something the views show may have changed (an import, a rule): read the same range again. */
    void refresh();
}
