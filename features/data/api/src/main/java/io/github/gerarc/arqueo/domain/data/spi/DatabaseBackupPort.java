package io.github.gerarc.arqueo.domain.data.spi;

/** Takes a copy of the user's data, so what a plugin writes can always be recovered. Keeps only the latest few. */
public interface DatabaseBackupPort {

    void backup();

    /** Nothing is copied. */
    static DatabaseBackupPort none() {
        return () -> { };
    }
}
