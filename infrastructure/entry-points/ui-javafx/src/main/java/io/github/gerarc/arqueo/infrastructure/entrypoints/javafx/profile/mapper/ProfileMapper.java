package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.mapper;

import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.profile.model.CategorySpend;
import io.github.gerarc.arqueo.domain.profile.model.FinancialProfile;
import io.github.gerarc.arqueo.domain.profile.model.NetWorthPoint;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.mapper.CategoryNames;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.viewmodel.ProfileVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.viewmodel.ProfileVm.CategoryVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.viewmodel.ProfileVm.CostVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.viewmodel.ProfileVm.WorthVm;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Turns a financial profile into the view model of the Profile view, resolving the category labels. */
public final class ProfileMapper {

    private final Messages messages;
    private final EnumLabels enumLabels;

    public ProfileMapper(Messages messages) {
        this.messages = messages;
        this.enumLabels = new EnumLabels(messages);
    }

    public ProfileVm map(FinancialProfile profile, List<Category> categories) {
        CategoryNames names = new CategoryNames(messages);
        names.update(categories);
        Map<UUID, String> labels = new HashMap<>();
        for (Category category : categories) {
            labels.put(category.id(), names.display(category));
        }
        Optional<NetWorthPoint> latest = profile.latest();
        return new ProfileVm(profile.currency(), profile.empty(), profile.totals().income().amount().doubleValue(),
                profile.totals().expense().amount().negate().doubleValue(),
                profile.totals().net().amount().doubleValue(), number(profile.savingsRate()),
                profile.averageMonthlySpend().amount().doubleValue(),
                profile.spendingByCategory().stream().map(spend -> category(spend, labels)).toList(),
                profile.costs().stream().map(line -> new CostVm(enumLabels.transactionType(line.type()),
                        line.amount().amount().doubleValue())).toList(),
                profile.totalCosts().amount().doubleValue(), number(profile.costsShareOfIncome()),
                profile.netWorth().stream().map(point -> new WorthVm(point.month().atEndOfMonth(),
                        point.netWorth().amount().doubleValue(), point.assets().amount().doubleValue(),
                        point.debts().amount().doubleValue())).toList(),
                latest.map(point -> point.liquid().amount().doubleValue()).orElse(null),
                latest.map(point -> point.debts().amount().doubleValue()).orElse(null),
                latest.map(point -> point.netWorth().amount().doubleValue()).orElse(null),
                number(profile.runwayMonths()), number(profile.debtRatio()));
    }

    private CategoryVm category(CategorySpend spend, Map<UUID, String> labels) {
        String label = spend.categoryId().map(id -> labels.getOrDefault(id, messages.get("profile.uncategorised")))
                .orElseGet(() -> messages.get("profile.uncategorised"));
        return new CategoryVm(label, spend.amount().amount().doubleValue(), spend.share().doubleValue());
    }

    private static Double number(Optional<BigDecimal> value) {
        return value.map(BigDecimal::doubleValue).orElse(null);
    }
}
