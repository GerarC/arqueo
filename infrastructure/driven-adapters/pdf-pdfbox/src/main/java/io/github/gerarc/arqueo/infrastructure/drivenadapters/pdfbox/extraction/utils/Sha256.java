package io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.extraction.utils;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.extraction.utils.constants.Sha256Constants.BUFFER_SIZE;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** Computes the SHA-256 of a file's bytes as lowercase hexadecimal. */
public final class Sha256 {

    private Sha256() {
    }

    /**
     * Hashes the whole file, streaming it.
     *
     * @throws IOException if the file cannot be read
     */
    public static String of(Path file) throws IOException {
        try (InputStream in = Files.newInputStream(file)) {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[BUFFER_SIZE];
            int read;
            while ((read = in.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is required by the Java platform", e);
        }
    }
}
