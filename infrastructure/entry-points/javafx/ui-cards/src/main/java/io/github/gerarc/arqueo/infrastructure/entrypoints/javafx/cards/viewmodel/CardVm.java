package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.viewmodel;

import java.util.List;
import java.util.Optional;

public record CardVm(String name, String cut, Optional<String> dueDate, String total, String currency, List<FigureVm> figures,
        Optional<UsageVm> usage, List<PurchaseVm> purchases, boolean detailsRead,
        List<CycleVm> cycles) {
}
