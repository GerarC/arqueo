package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants.PluginHostConstants.APPROVAL_FILE_NAME;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants.PluginHostConstants.APPROVAL_SEPARATOR;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants.PluginHostConstants.SHA256_HEX_LENGTH;

/**
 * The approved plugin hashes, one {@code hash<TAB>file name} per line in a UTF-8 file next to the plugins folder. A missing,
 * unreadable or garbled file means that nothing is approved: the safe answer.
 */
public final class ApprovalFile {

    private final Path file;

    /**
     * @param pluginDirectory the plugins folder; the approvals live next to it, never inside it, so a copied or
     *                        synced plugins folder cannot bring approvals along
     */
    public ApprovalFile(Path pluginDirectory) {
        this.file = pluginDirectory.toAbsolutePath().getParent().resolve(APPROVAL_FILE_NAME);
    }

    /** Approved hashes with the file name they were approved under. */
    public Map<String, String> read() {
        Map<String, String> approved = new LinkedHashMap<>();
        if (!Files.isRegularFile(file)) {
            return approved;
        }
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                int separator = line.indexOf(APPROVAL_SEPARATOR);
                String hash = (separator < 0 ? line : line.substring(0, separator)).strip();
                if (hash.length() == SHA256_HEX_LENGTH && hash.chars().allMatch(c -> Character.digit(c, 16) >= 0)) {
                    approved.put(hash.toLowerCase(Locale.ROOT), separator < 0 ? "" : line.substring(separator + 1).strip());
                }
            }
        } catch (IOException | RuntimeException _) {
            return new LinkedHashMap<>();
        }
        return approved;
    }

    public void approve(String sha256, String fileName) {
        Map<String, String> approved = read();
        approved.put(sha256, fileName);
        write(approved);
    }

    public void revoke(String sha256) {
        Map<String, String> approved = read();
        if (approved.remove(sha256) != null) {
            write(approved);
        }
    }

    private void write(Map<String, String> approved) {
        List<String> lines = new ArrayList<>();
        approved.forEach((hash, name) -> lines.add(hash + APPROVAL_SEPARATOR + name));
        try {
            Files.createDirectories(file.getParent());
            Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
            Files.write(temporary, lines, StandardCharsets.UTF_8);
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
