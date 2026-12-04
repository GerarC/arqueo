package io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.extraction.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class Sha256Test {

    /** SHA-256 of the three bytes "abc" (FIPS 180-2 test vector). */
    private static final String ABC_DIGEST = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad";
    /** SHA-256 of an empty input. */
    private static final String EMPTY_DIGEST = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855";

    @TempDir
    Path tempDir;

    @Test
    void hashOfKnownTextMatchesThePublishedVector() throws IOException {
        Path file = tempDir.resolve("abc.bin");
        Files.write(file, "abc".getBytes(StandardCharsets.US_ASCII));

        assertThat(Sha256.of(file)).isEqualTo(ABC_DIGEST);
    }

    @Test
    void emptyFileHashesToTheDigestOfNothing() throws IOException {
        Path file = tempDir.resolve("empty.pdf");
        Files.write(file, new byte[0]);

        assertThat(Sha256.of(file)).isEqualTo(EMPTY_DIGEST);
    }

    @Test
    void bigFileIsStreamedAndHashedLikeTheWholeArray() throws IOException, NoSuchAlgorithmException {
        // Several times the 8 KiB buffer, with a length that is not a multiple of it.
        byte[] content = new byte[3 * 1024 * 1024 + 1234];
        for (int i = 0; i < content.length; i++) {
            content[i] = (byte) (i * 31 + 7);
        }
        Path file = tempDir.resolve("big.pdf");
        Files.write(file, content);

        String expected = hex(MessageDigest.getInstance("SHA-256").digest(content));

        assertThat(Sha256.of(file)).isEqualTo(expected);
    }

    @Test
    void hashIsStableAcrossCallsAndIsLowercaseHex() throws IOException {
        Path file = tempDir.resolve("stable.pdf");
        Files.writeString(file, "%PDF-1.4 synthetic content");

        String first = Sha256.of(file);
        String second = Sha256.of(file);

        assertThat(first).isEqualTo(second).hasSize(64).matches("[0-9a-f]{64}");
    }

    @Test
    void changingOneByteChangesTheHash() throws IOException {
        Path file = tempDir.resolve("changed.pdf");
        Files.writeString(file, "%PDF-1.4 synthetic content A");
        String before = Sha256.of(file);

        Files.writeString(file, "%PDF-1.4 synthetic content B");

        assertThat(Sha256.of(file)).isNotEqualTo(before);
    }

    @Test
    void missingFileIsReportedAsIoException() {
        Path missing = tempDir.resolve("does-not-exist.pdf");

        assertThatThrownBy(() -> Sha256.of(missing)).isInstanceOf(IOException.class);
    }

    private static String hex(byte[] bytes) {
        StringBuilder text = new StringBuilder();
        for (byte b : bytes) {
            text.append(String.format("%02x", b));
        }
        return text.toString();
    }
}
