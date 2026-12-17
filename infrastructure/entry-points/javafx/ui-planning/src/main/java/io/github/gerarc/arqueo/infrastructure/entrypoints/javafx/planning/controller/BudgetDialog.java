package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.controller;

import io.github.gerarc.arqueo.uikit.util.convert.OptionConverter;
import io.github.gerarc.arqueo.domain.planning.model.SaveBudgetCommand;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.viewmodel.CategoryOptionVm;
import io.github.gerarc.arqueo.uikit.component.atom.AmountField;
import io.github.gerarc.arqueo.uikit.component.organism.FormDialog;
import javafx.beans.binding.Bindings;
import javafx.scene.control.ComboBox;
import javafx.stage.Window;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * The add/edit dialog of a budget: an expense category and its monthly cap. The tab saves the command; a rejected
 * command shows its error here and the dialog stays open.
 */
final class BudgetDialog {

    private static final double FIELD_WIDTH = 280;
    /** Saves a command; calls {@code done} on success or {@code fail} with the text of the error. */
    @FunctionalInterface
    interface Saver {
        void save(SaveBudgetCommand command, Runnable done, Consumer<String> fail);
    }

    private final Messages messages;

    BudgetDialog(Messages messages) {
        this.messages = messages;
    }

    /**
     * @param category the category chosen at the start; empty for a new budget (any expense category)
     * @param cap      the current cap when editing, or empty
     */
    void show(Window owner, Currency currency, List<CategoryOptionVm> categories, Optional<UUID> category,
            Optional<BigDecimal> cap, Saver saver) {
        FormDialog dialog = new FormDialog(owner, messages.get(category.isPresent() ? "planning.budget.title.edit"
                : "planning.budget.title.add"));
        ComboBox<CategoryOptionVm> box = new ComboBox<>();
        box.getItems().setAll(categories);
        box.setConverter(new OptionConverter<>(option -> option == null ? "" : option.label()));
        category.flatMap(id -> categories.stream().filter(option -> option.id().equals(id)).findFirst())
                .ifPresent(box::setValue);
        box.setDisable(category.isPresent());
        AmountField amount = new AmountField(cap.orElse(null), 2);
        amount.setPrefWidth(FIELD_WIDTH);
        dialog.setHint(messages.get("planning.budget.hint"));
        dialog.addField(messages.get("planning.budget.field.category"), box);
        dialog.addField(messages.get("planning.budget.field.cap", currency.getCurrencyCode()), amount);
        dialog.setPreferredWidth(FIELD_WIDTH + 140);
        dialog.setProblem(Bindings.createStringBinding(() -> problem(box.getValue(), amount.amount()),
                box.valueProperty(), amount.textProperty()));
        dialog.setSubmitter((accepted, rejected) -> saver.save(new SaveBudgetCommand(box.getValue().id(),
                new Money(amount.amount().orElseThrow(), currency)), accepted, rejected));
        dialog.showAndWait();
    }

    /** Why the budget cannot be saved yet, or null when it can. */
    private String problem(CategoryOptionVm category, Optional<BigDecimal> amount) {
        if (category == null) {
            return messages.get("planning.budget.problem.category");
        }
        if (amount.isEmpty() || amount.get().signum() <= 0) {
            return messages.get("planning.budget.problem.cap");
        }
        return null;
    }
}
