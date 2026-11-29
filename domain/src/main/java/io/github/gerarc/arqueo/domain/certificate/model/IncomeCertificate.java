package io.github.gerarc.arqueo.domain.certificate.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * The figures of a certificate of income and withholdings by labor income (form 220) of a taxable year. A box the
 * document prints with a dash is absent; a box it prints as zero is present with value zero (empty is not zero).
 *
 * @param fileSha256 SHA-256 of the file it was read from
 * @param year       the taxable year
 * @param from       first day of the certified period
 * @param to         last day of the certified period
 * @param boxes      the printed boxes by number
 */
public record IncomeCertificate(String fileSha256, int year, LocalDate from, LocalDate to,
        Map<Integer, BigDecimal> boxes) {

    public IncomeCertificate {
        Objects.requireNonNull(fileSha256, "fileSha256");
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
        boxes = Map.copyOf(boxes);
    }

    /** The value of a box; empty when the document leaves it empty. */
    public Optional<BigDecimal> box(int number) {
        return Optional.ofNullable(boxes.get(number));
    }

    /** The value of a box, or zero when it is empty. */
    public BigDecimal boxOrZero(int number) {
        return boxes.getOrDefault(number, BigDecimal.ZERO);
    }
}
