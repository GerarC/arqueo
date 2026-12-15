package io.github.gerarc.arqueo.pluginapi.domain.account.api;

import java.util.List;

/** Read-only list of the years that have data. Needs the permission {@code READ_ACCOUNTS}. */
public interface ListAccountYearsServicePort {

    /** The years that have data; calls may take a moment, so do not make them on a UI thread. */
    List<Integer> years();
}
