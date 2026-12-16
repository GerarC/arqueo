package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.controller;

import io.github.gerarc.arqueo.uikit.component.atom.SectionTitle;
import io.github.gerarc.arqueo.pluginapi.domain.settings.model.BoundSettings;
import io.github.gerarc.arqueo.pluginapi.domain.settings.model.SettingField;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.utils.constants.PluginsConstants.GAP;

/**
 * Draws the settings sections plugins described as data. What the user chooses is written to the store of the plugin
 * that contributed the section; a plugin that stopped (its store refuses) leaves the field as it was. The texts are the
 * plugin's own, not translated by Arqueo.
 */
public final class PluginSettingsSections {

    private static final System.Logger LOG = System.getLogger(PluginSettingsSections.class.getName());

    private final VBox root = new VBox(GAP);

    public Node root() {
        return root;
    }

    public void show(List<BoundSettings> sections) {
        root.getChildren().clear();
        for (BoundSettings bound : sections) {
            Label title = new SectionTitle(bound.section().title());
            VBox box = new VBox(4, title);
            bound.section().fields().forEach(field -> box.getChildren().add(row(bound, field)));
            root.getChildren().add(box);
        }
    }

    private Node row(BoundSettings bound, SettingField field) {
        String current = bound.read().apply(field.key()).orElse(field.defaultValue());
        Node editor = switch (field.type()) {
            case BOOLEAN -> {
                CheckBox box = new CheckBox();
                box.setSelected(Boolean.parseBoolean(current));
                box.selectedProperty().addListener((o, before, now) -> store(bound, field, Boolean.toString(now)));
                yield box;
            }
            case CHOICE -> {
                ChoiceBox<String> choice = new ChoiceBox<>();
                choice.getItems().setAll(field.choices());
                choice.setValue(field.choices().contains(current) ? current : field.defaultValue());
                choice.valueProperty().addListener((o, before, now) -> store(bound, field, now));
                yield choice;
            }
            case NUMBER, TEXT -> {
                TextField text = new TextField(current);
                text.focusedProperty().addListener((o, before, focused) -> {
                    if (!focused) {
                        accept(bound, field, text);
                    }
                });
                text.setOnAction(event -> accept(bound, field, text));
                HBox.setHgrow(text, Priority.ALWAYS);
                yield text;
            }
        };
        Label label = new Label(field.label());
        label.setWrapText(true);
        HBox line = new HBox(GAP, label, editor);
        line.setAlignment(Pos.CENTER_LEFT);
        return line;
    }

    /** A number field only takes a number; anything else puts the stored value back. */
    private void accept(BoundSettings bound, SettingField field, TextField text) {
        String value = text.getText().strip();
        if (field.type() == io.github.gerarc.arqueo.pluginapi.domain.settings.model.SettingType.NUMBER) {
            try {
                new java.math.BigDecimal(value);
            } catch (NumberFormatException e) {
                text.setText(bound.read().apply(field.key()).orElse(field.defaultValue()));
                return;
            }
        }
        store(bound, field, value);
    }

    private void store(BoundSettings bound, SettingField field, String value) {
        try {
            bound.write().accept(field.key(), value);
        } catch (RuntimeException e) {
            LOG.log(System.Logger.Level.WARNING, "A plugin setting could not be saved (" + bound.pluginId() + ")", e);
        }
    }
}
