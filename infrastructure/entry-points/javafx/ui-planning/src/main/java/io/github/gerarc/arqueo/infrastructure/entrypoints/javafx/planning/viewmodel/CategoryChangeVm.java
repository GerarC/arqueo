package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.viewmodel;

import java.util.List;
import java.util.UUID;
import java.util.Optional;
/** The spending of one category in two periods, with its label already resolved. */
public record CategoryChangeVm(Optional<UUID> categoryId, String label, double current, double previous, double difference, Double ratio,
        List<SpendingDriverVm> drivers) {
}
