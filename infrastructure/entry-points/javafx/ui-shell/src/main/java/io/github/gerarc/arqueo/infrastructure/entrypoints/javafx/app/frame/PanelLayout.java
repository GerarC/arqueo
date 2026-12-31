package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.utils.constants.MainWindowConstants.NARROW_WIDTH;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.utils.constants.MainWindowConstants.COMPACT_WIDTH;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.utils.constants.MainWindowConstants.PHONE_WIDTH;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.LayoutPreference;
import io.github.gerarc.arqueo.uikit.component.template.AppShell;
import javafx.scene.layout.StackPane;

/**
 * The side panels of the window: restores which ones were open, saves every choice the user makes, adds the keyboard
 * shortcuts (Ctrl+B for the left panel, Ctrl+Shift+B for the right one) and folds the filters panel by itself while
 * the window is narrow.
 */
public final class PanelLayout {

    private final LayoutPreference layout = new LayoutPreference();
    private AppShell shell;
    /** True when the filters panel is folded because the window is narrow, not because the user chose it. */
    private boolean autoCollapsedRight;
    /** The same for the navigation, which only folds to its rail in a narrower window still. */
    private boolean autoCollapsedLeft;

    /** Connects to the shell and the window root. */
    public void install(AppShell shell, StackPane stack) {
        this.shell = shell;
        shell.leftExpandedProperty().set(layout.leftExpanded().orElse(true));
        shell.rightExpandedProperty().set(layout.rightExpanded().orElse(true));
        layout.leftWidth().ifPresent(shell.leftWidthProperty()::set);
        layout.rightWidth().ifPresent(shell.rightWidthProperty()::set);
        shell.leftWidthProperty().addListener((_, _, width) -> layout.saveLeftWidth(width.doubleValue()));
        shell.rightWidthProperty().addListener((_, _, width) -> layout.saveRightWidth(width.doubleValue()));
        stack.widthProperty().addListener((observable, previous, width) -> {
            double now = width.doubleValue();
            if (now <= 0) {
                return;
            }
            stack.getStyleClass().removeAll("arqueo-compact", "arqueo-phone");
            if (now < PHONE_WIDTH) {
                stack.getStyleClass().add("arqueo-phone");
            }
            if (now < COMPACT_WIDTH) {
                stack.getStyleClass().add("arqueo-compact");
            }
            // The window folds and unfolds the side panels by itself; this is never saved as the user's choice.
            boolean phone = now < PHONE_WIDTH;
            if (phone != shell.drawersProperty().get()) {
                // Drawers start closed; leaving the phone layout, the rules below unfold what the width allows.
                if (phone) {
                    autoCollapsedRight |= shell.rightExpandedProperty().get();
                    autoCollapsedLeft |= shell.leftExpandedProperty().get();
                }
                shell.leftExpandedProperty().set(false);
                shell.rightExpandedProperty().set(false);
                shell.drawersProperty().set(phone);
            }
            if (now < NARROW_WIDTH && shell.rightExpandedProperty().get() && !phone) {
                autoCollapsedRight = true;
                shell.rightExpandedProperty().set(false);
            } else if (now >= NARROW_WIDTH && autoCollapsedRight) {
                autoCollapsedRight = false;
                shell.rightExpandedProperty().set(true);
            }
            if (now < COMPACT_WIDTH && shell.leftExpandedProperty().get() && !phone) {
                autoCollapsedLeft = true;
                shell.leftExpandedProperty().set(false);
            } else if (now >= COMPACT_WIDTH && autoCollapsedLeft) {
                autoCollapsedLeft = false;
                shell.leftExpandedProperty().set(true);
            }
        });
    }

    /** The user folds or unfolds the left panel: the choice is kept for the next start. */
    public void left(boolean open) {
        shell.leftExpandedProperty().set(open);
        // Opening a drawer is not a choice about the panel of the desktop window.
        if (!shell.drawersProperty().get()) {
            autoCollapsedLeft = false;
            layout.saveLeftExpanded(open);
        }
    }

    /** The user folds or unfolds the filters panel: the choice is kept, and a narrow window stops overriding it. */
    public void right(boolean open) {
        shell.rightExpandedProperty().set(open);
        if (!shell.drawersProperty().get()) {
            autoCollapsedRight = false;
            layout.saveRightExpanded(open);
        }
    }

    /** Choosing something in a drawer puts it away. */
    public void closeDrawers() {
        if (shell != null && shell.drawersProperty().get()) {
            shell.leftExpandedProperty().set(false);
            shell.rightExpandedProperty().set(false);
        }
    }

    public void toggleLeft() {
        left(!shell.leftExpandedProperty().get());
    }

    public void toggleRight() {
        right(!shell.rightExpandedProperty().get());
    }
}
