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

    private final System.Logger log = System.getLogger(FileTaxParametersAdapter.class.getName());
    private final Path directory;

    public FileTaxParametersAdapter(Path directory) {
        this.directory = Objects.requireNonNull(directory, "directory");
    }

    @Override
    public Optional<TaxParameters> find(int year) {
        try {
            Path file = file(year);
            if (Files.exists(file)) {
                TaxParameters read = ParametersFileMapper.parse(year, Files.readString(file, StandardCharsets.UTF_8));
                log.log(System.Logger.Level.INFO, "Tax parameters file read for year {0}", year);
                return Optional.of(read);
            }
            try (InputStream bundled = getClass().getResourceAsStream("/tax/" + file.getFileName())) {
                if (bundled == null) {
                    return Optional.empty();
                }
                String text = new String(bundled.readAllBytes(), StandardCharsets.UTF_8);
                Files.createDirectories(directory);
                Files.writeString(file, text, StandardCharsets.UTF_8);
                log.log(System.Logger.Level.INFO, "Tax parameters file created for year {0}", year);
                return Optional.of(ParametersFileMapper.parse(year, text));
            }
        } catch (IOException e) {
            log.log(System.Logger.Level.ERROR, "Reading tax parameters for year {0} failed: {1}", year, e.getClass().getSimpleName());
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
            log.log(System.Logger.Level.INFO, "Tax parameters file saved for year {0}", parameters.year());
        } catch (IOException e) {
            log.log(System.Logger.Level.ERROR, "Writing tax parameters for year {0} failed: {1}", parameters.year(), e.getClass().getSimpleName());
            throw new UncheckedIOException(e);
        }
    }

    private Path file(int year) {
        return directory.resolve("tax-parameters-" + year + ".properties");
    }
}
