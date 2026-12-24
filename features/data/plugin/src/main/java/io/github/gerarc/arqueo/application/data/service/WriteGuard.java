package io.github.gerarc.arqueo.application.data.service;

/** What stands between an actor and the data before it writes. */
public interface WriteGuard {

    /** Fails when the actor would pass its limit, and backs the data up before a plugin's first write. */
    void check(String actor, int changes);
}
