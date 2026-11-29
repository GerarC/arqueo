package io.github.gerarc.arqueo.infrastructure.drivenadapters.taxparameters.parameters.adapter;

import io.github.gerarc.arqueo.domain.tax.model.TaxBracket;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;
import io.github.gerarc.arqueo.domain.tax.spi.TaxParametersPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.taxparameters.parameters.mapper.ParametersFileMapper;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Keeps one file per taxable year, {@code tax-parameters-<year>.properties}, in a directory. When a year has no
 * file yet and a starting file for it is bundled, the bundled one is copied there first (its values keep their
 * statuses, so the user still checks the unconfirmed ones).
 */
public final class FileTaxParametersAdapter implements TaxParametersPort {

    private final Path directory;

    public FileTaxParametersAdapter(Path directory) {
        this.directory = Objects.requireNonNull(directory, "directory");
    }

    @Override
    public Optional<TaxParameters> find(int year) {
        try {
            Path file = file(year);
            if (Files.exists(file)) {
                return Optional.of(ParametersFileMapper.parse(year, Files.readString(file, StandardCharsets.UTF_8)));
            }
            try (InputStream bundled = getClass().getResourceAsStream("/tax/" + file.getFileName())) {
                if (bundled == null) {
                    return Optional.empty();
                }
                String text = new String(bundled.readAllBytes(), StandardCharsets.UTF_8);
                Files.createDirectories(directory);
                Files.writeString(file, text, StandardCharsets.UTF_8);
                return Optional.of(ParametersFileMapper.parse(year, text));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public Optional<List<TaxBracket>> bundledBrackets(int year) {
        try (InputStream bundled = getClass().getResourceAsStream("/tax/tax-parameters-" + year + ".properties")) {
            if (bundled == null) {
                return Optional.empty();
            }
            List<TaxBracket> brackets = ParametersFileMapper.parse(year,
                    new String(bundled.readAllBytes(), StandardCharsets.UTF_8)).brackets();
            return brackets.isEmpty() ? Optional.empty() : Optional.of(brackets);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public void save(TaxParameters parameters) {
        try {
            Files.createDirectories(directory);
            Files.writeString(file(parameters.year()), ParametersFileMapper.write(parameters), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private Path file(int year) {
        return directory.resolve("tax-parameters-" + year + ".properties");
    }
}
