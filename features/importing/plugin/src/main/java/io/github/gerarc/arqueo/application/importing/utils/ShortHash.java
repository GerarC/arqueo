package io.github.gerarc.arqueo.application.importing.utils;

/** The first characters of a file hash, enough to follow a file in the log. */
public final class ShortHash {

    private ShortHash() {
    }

    public static String of(String sha256) {
        return sha256.substring(0, Math.min(8, sha256.length()));
    }
}
