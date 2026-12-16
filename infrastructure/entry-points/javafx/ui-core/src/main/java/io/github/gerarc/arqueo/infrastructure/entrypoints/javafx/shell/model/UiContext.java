package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiHost;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.CategoryNames;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.function.Function;

/**
 * What a UI plugin gets from the window it is shown in. The window is built after the kernel starts (it depends on the
 * language and the stage), so a plugin contributes a factory and receives this context when the window asks for the
 * view.
 *
 * @param messages     the texts in the language of the window
 * @param formats      number, date and money formats of the window
 * @param labels       labels of the domain enumerations
 * @param accountLabel the name to show for an account, if it is known
 * @param categoryNames the categories the window knows and their display names (the classification keeps them current)
 * @param background   where blocking reads run (several at once)
 * @param writer       where the calls that write run, one at a time
 * @param ui           the UI thread
 * @param host         what the plugin can ask of the window
 */
public record UiContext(Messages messages, DisplayFormats formats, EnumLabels labels,
        Function<UUID, Optional<String>> accountLabel, CategoryNames categoryNames, Executor background, Executor writer, Executor ui,
        UiHost host) {
}
