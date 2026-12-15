package io.github.gerarc.arqueo.uikit.util.archfixture;

import io.github.gerarc.arqueo.uikit.component.atom.Badge;

/** Meta-test fixture: a utility that depends on a component. The architecture rule must report it. */
@SuppressWarnings("unused")
public final class LeakingUtility {

    private final Badge badge = null;
}
