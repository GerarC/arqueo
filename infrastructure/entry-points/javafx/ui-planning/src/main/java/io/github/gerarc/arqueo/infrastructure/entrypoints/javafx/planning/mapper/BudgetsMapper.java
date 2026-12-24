package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.mapper;

import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.classification.model.CategoryKind;
import io.github.gerarc.arqueo.domain.planning.model.BudgetProgress;
import io.github.gerarc.arqueo.domain.planning.model.BudgetReport;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.CategoryNames;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.viewmodel.BudgetVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.viewmodel.BudgetsVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.viewmodel.CategoryOptionVm;

import java.time.format.TextStyle;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/** Turns a budget report into the view model of the budgets tab, resolving the category labels. */
public final class BudgetsMapper {

    private final Messages messages;
    private final Locale locale;

    public BudgetsMapper(Messages messages, Locale locale) {
        this.messages = messages;
        this.locale = locale;
    }

    public BudgetsVm map(BudgetReport report, List<Category> categories) {
        CategoryNames names = new CategoryNames(messages);
        names.update(categories);
        Map<UUID, String> labels = new HashMap<>();
        for (Category category : categories) {
            labels.put(category.id(), names.display(category));
        }
        List<BudgetVm> budgets = report.budgets().stream().map(item -> budget(item, labels)).toList();
        List<CategoryOptionVm> options = categories.stream().filter(category -> category.kind() == CategoryKind.EXPENSE)
                .map(category -> new CategoryOptionVm(category.id(), names.display(category))).toList();
        String month = report.month().getMonth().getDisplayName(TextStyle.FULL_STANDALONE, locale) + " "
                + report.month().getYear();
        return new BudgetsVm(report.currency(), month,
                new DateRange(report.month().atDay(1), report.month().atEndOfMonth()), budgets, options);
    }

    private BudgetVm budget(BudgetProgress item, Map<UUID, String> labels) {
        String label = labels.getOrDefault(item.budget().categoryId(), messages.get("profile.uncategorised"));
        return new BudgetVm(item.budget().id(), item.budget().categoryId(), label,
                item.budget().monthlyCap().amount().doubleValue(), item.spent().amount().doubleValue(),
                item.share().doubleValue(), item.status());
    }
}
