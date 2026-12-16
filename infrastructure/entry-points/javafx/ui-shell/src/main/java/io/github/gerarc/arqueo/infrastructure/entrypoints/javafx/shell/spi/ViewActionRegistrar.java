package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi;

/** Lets the window announce the shortcut action of each view it lists, once the views of the plugins are known. */
public interface ViewActionRegistrar {

    /**
     * Registers (or renames) the action that shows a view.
     *
     * @param actionId the id of the action
     * @param title    its name in the shortcut list, already translated
     * @param position the place of the view in the menu: the first ten get Ctrl+1 to Ctrl+0
     */
    void register(String actionId, String title, int position);
}
