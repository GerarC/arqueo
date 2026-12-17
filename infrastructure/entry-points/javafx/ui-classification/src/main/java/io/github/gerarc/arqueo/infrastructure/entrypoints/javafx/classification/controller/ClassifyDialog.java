package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.controller;

import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.classification.model.ClassifyMovementCommand;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.CategoryNames;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.viewmodel.UnclassifiedVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.uikit.component.organism.FormDialog;
import javafx.scene.control.*;
import javafx.stage.Window;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

/** The "Classify..." dialog of one movement: pick a type and/or a category, or clear the manual classification. */
final class ClassifyDialog {

    private final Messages messages;
    private final EnumLabels labels;
    private final CategoryNames names;

    ClassifyDialog(Messages messages, EnumLabels labels, CategoryNames names) {
        this.messages = messages;
        this.labels = labels;
        this.names = names;
    }

    /** Empty when cancelled; a command with no type and no category when the user chose to clear. */
    Optional<ClassifyMovementCommand> show(Window owner, UnclassifiedVm row) {
        // The description of the movement is what is being classified, so it goes before the explanation.
        return ask(owner, row.description() + System.lineSeparator() + messages.get("classification.classify.hint"),
                row.movementId(), true);
    }

    /** The type and category for several movements at once; the command only carries them (its id is a placeholder). */
    Optional<ClassifyMovementCommand> showMany(Window owner, int count) {
        return ask(owner, messages.get("classification.classify.many", count), new UUID(0, 0), false);
    }

    private Optional<ClassifyMovementCommand> ask(Window owner, String hint, UUID movementId, boolean canClear) {
        FormDialog dialog = new FormDialog(owner, messages.get("classification.classify.title"));
        ComboBox<Optional<TransactionType>> type = ChoiceBoxes.types(messages, labels, Optional.empty());
        ComboBox<Optional<Category>> category = ChoiceBoxes.categories(messages, names, Optional.empty());
        dialog.setHint(hint);
        dialog.addField(messages.get("classification.rule.field.type"), type);
        dialog.addField(messages.get("classification.rule.field.category"), category);
        AtomicReference<ClassifyMovementCommand> chosen = new AtomicReference<>();
        dialog.setSubmitter((accepted, rejected) -> {
            chosen.set(new ClassifyMovementCommand(movementId, type.getValue(),
                    category.getValue().map(Category::id)));
            accepted.run();
        });
        if (canClear) {
            dialog.addAction(messages.get("classification.button.clear"), () -> chosen.set(
                    new ClassifyMovementCommand(movementId, Optional.empty(), Optional.empty())));
        }
        dialog.showAndWait();
        return Optional.ofNullable(chosen.get());
    }
}
