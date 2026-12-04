package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.controller;

import io.github.gerarc.arqueo.domain.classification.model.CategoryKind;
import io.github.gerarc.arqueo.domain.classification.model.CreateCategoryCommand;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.model.ClassificationTabContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.viewmodel.CategoryVm;
import io.github.gerarc.arqueo.uikit.component.organism.DataTable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.utils.constants.ClassificationControllerConstants.MAX_CATEGORY_NAME;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/** The categories tab: the list of categories and a form to create a custom one. */
final class CategoriesTab {

    private final ClassificationTabContext ctx;
    private final DataTable<CategoryVm> categories = new DataTable<>();

    CategoriesTab(ClassificationTabContext ctx) {
        this.ctx = ctx;
        var m = ctx.messages();
        categories.column(m.get("classification.category.column.name"), CategoryVm::nameText)
                .column(m.get("classification.category.column.kind"), CategoryVm::kindText)
                .column(m.get("classification.category.column.origin"), CategoryVm::originText)
                .placeholder(m.get("classification.category.empty"), "");
    }

    void setItems(List<CategoryVm> items) {
        categories.setItems(items);
    }

    Node node() {
        var m = ctx.messages();
        TextField name = new TextField();
        name.setPromptText(m.get("classification.category.newName"));
        name.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().length() <= MAX_CATEGORY_NAME ? change : null));
        ComboBox<CategoryKind> kind = new ComboBox<>();
        kind.getItems().setAll(CategoryKind.values());
        kind.setConverter(new StringConverter<>() {
            @Override
            public String toString(CategoryKind value) {
                return value == null ? "" : ctx.mapper().kind(value);
            }

            @Override
            public CategoryKind fromString(String text) {
                return null;
            }
        });
        kind.setValue(CategoryKind.EXPENSE);
        Button create = new Button(m.get("classification.category.create"));
        create.setOnAction(event -> ctx.presenters().createCategory().create(
                new CreateCategoryCommand(name.getText(), kind.getValue()),
                category -> {
                    name.clear();
                    ctx.clearError().run();
                    ctx.reloadCategories().run();
                },
                ctx.onError()::accept));
        Label note = new Label(m.get("classification.category.note"));
        note.setWrapText(true);
        note.getStyleClass().add("uk-muted");
        HBox form = new HBox(S, name, kind, create);
        form.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(name, Priority.ALWAYS);
        VBox box = new VBox(S, note, form, categories);
        box.setPadding(new Insets(S, 0, 0, 0));
        VBox.setVgrow(categories, Priority.ALWAYS);
        return box;
    }
}
