package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * What a UI plugin gets from the window it is shown in. The window is built after the kernel starts (it depends on the
 * language and the stage), so a plugin contributes a factory and receives this context when the window asks for the
 * view.
 *
 * @param messages       the texts in the language of the window
 * @param formats        number, date and money formats of the window
 * @param labels         labels of the domain enumerations
 * @param accountLabel   the name to show for an account, if it is known
 * @param background     where blocking calls run
 * @param ui             the UI thread
 * @param openTransfers  opens the internal transfers window
 * @param health         shows the state of the data in the health pill (alerts, whether one is severe)
 * @param badge          sets, or clears with null, the badge of a menu entry (the entry id, the text)
 */
public record UiContext(Messages messages, DisplayFormats formats, EnumLabels labels,
        Function<UUID, Optional<String>> accountLabel, Executor background, Executor ui, Runnable openTransfers,
        BiConsumer<Integer, Boolean> health, BiConsumer<String, String> badge) {
}
