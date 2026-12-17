package io.github.gerarc.arqueo.uikit.component.organism.model;

import java.util.function.Consumer;

/**
 * What a form dialog does when Save is pressed. It must call {@code accepted} when the work was done (the dialog
 * closes) or {@code rejected} with a message (the dialog stays open and shows it), on the FX thread.
 */
@FunctionalInterface
public interface FormSubmitter {

    void submit(Runnable accepted, Consumer<String> rejected);
}
