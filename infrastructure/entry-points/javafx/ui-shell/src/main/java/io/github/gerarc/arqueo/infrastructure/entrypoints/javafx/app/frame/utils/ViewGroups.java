package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame.utils;

import java.util.List;
import java.util.Set;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame.utils.constants.ViewGroupsConstants.GROUPS;

/** Which group of the menu a view belongs to, by what the user comes to it for. */
public final class ViewGroups {

    private ViewGroups() {
    }

    /** The position of the group of a view; views nobody listed go with the last one. */
    public static int of(String viewId) {
        for (int i = 0; i < GROUPS.size(); i++) {
            if (GROUPS.get(i).contains(viewId)) {
                return i;
            }
        }
        return GROUPS.size() - 1;
    }
}
