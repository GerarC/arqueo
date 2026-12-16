package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.controller;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.taxentry.model.AddTaxEntryCommand;
import io.github.gerarc.arqueo.domain.taxentry.model.TaxEntryBlock;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.model.TaxTabContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.utils.TaxNumbers;
import io.github.gerarc.arqueo.uikit.component.organism.DialogFrame;
import io.github.gerarc.arqueo.uikit.theme.Theme;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.Supplier;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.utils.constants.TaxCertificatesConstants.FORM_220_BLOCKS;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.utils.constants.TaxCertificatesConstants.FORM_220_LABEL_KEYS;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.utils.constants.TaxCertificatesConstants.HELP_WIDTH;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.M;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/** The two ways to bring the employer certificate (form 220) in: import its PDF, or type its figures. */
final class TaxCertificatesTab {

    private final TaxTabContext ctx;
    private final Supplier<Window> window;
    private final IntConsumer goToYear;

    TaxCertificatesTab(TaxTabContext ctx, Supplier<Window> window, IntConsumer goToYear) {
        this.ctx = ctx;
        this.window = window;
        this.goToYear = goToYear;
    }

    Node node() {
        Button importPdf = new Button(ctx.messages().get("tax.entries.import220"));
        importPdf.setMaxWidth(Double.MAX_VALUE);
        importPdf.setOnAction(_ -> importCertificate());
        Button typed = new Button(ctx.messages().get("tax.entries.form220"));
        typed.setMaxWidth(Double.MAX_VALUE);
        typed.setOnAction(_ -> loadForm220());
        return new VBox(S, importPdf, typed);
    }

    /** Reads a form 220 PDF, stores its figures as entries and moves the window to the year it certifies. */
    private void importCertificate() {
        var m = ctx.messages();
        FileChooser chooser = new FileChooser();
        chooser.setTitle(m.get("tax.import220.title"));
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(m.get("tax.import220.filter"), "*.pdf"));
        File chosen = chooser.showOpenDialog(window.get());
        if (chosen == null) {
            return;
        }
        ctx.presenter().importCertificate(chosen.toPath(), result -> {
            ctx.success().accept(m.get("tax.import220.done", result.entries(), result.year()));
            if (ctx.year().getAsInt() != result.year()) {
                goToYear.accept(result.year());
            } else {
                ctx.reload().run();
            }
        }, ctx.onError());
    }

    /** Asks for the figures of the employer certificate (form 220) and adds each one as an entry. */
    private void loadForm220() {
        var m = ctx.messages();
        TextField[] fields = new TextField[FORM_220_LABEL_KEYS.length];
        GridPane grid = new GridPane();
        grid.setHgap(M);
        grid.setVgap(S);
        grid.setPadding(new Insets(M));
        Label help = new Label(m.get("tax.form220.help"));
        help.setWrapText(true);
        help.setMaxWidth(HELP_WIDTH);
        help.getStyleClass().add("uk-muted");
        grid.add(help, 0, 0, 2, 1);
        for (int i = 0; i < fields.length; i++) {
            fields[i] = new TextField();
            fields[i].setPromptText("0");
            grid.add(new Label(m.get(FORM_220_LABEL_KEYS[i])), 0, i + 1);
            grid.add(fields[i], 1, i + 1);
        }
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(window.get());
        dialog.setTitle(m.get("tax.form220.title"));
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane().sceneProperty().addListener((_, _, scene) -> {
            if (scene != null) {
                Theme.apply(scene);
            }
        });
        DialogFrame.undecorate(dialog);
        if (dialog.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            addEntries(fields);
        }
    }

    private void addEntries(TextField[] fields) {
        var m = ctx.messages();
        List<AddTaxEntryCommand> commands = new ArrayList<>();
        Currency cop = Currency.getInstance("COP");
        try {
            for (int i = 0; i < fields.length; i++) {
                if (fields[i].getText().isBlank()) {
                    continue;
                }
                BigDecimal value = TaxNumbers.parse(fields[i].getText());
                if (value.signum() != 0) {
                    TaxEntryBlock block = FORM_220_BLOCKS[i];
                    commands.add(new AddTaxEntryCommand(ctx.year().getAsInt(), block, m.get("tax.form220.concept"),
                            new Money(value, cop), m.get("tax.form220.concept")));
                }
            }
        } catch (NumberFormatException e) {
            ctx.warn().accept(m.get("tax.error.input"));
            return;
        }
        if (commands.isEmpty()) {
            ctx.warn().accept(m.get("tax.error.nothingToAdd"));
            return;
        }
        ctx.presenter().addEntries(commands, ctx.reload(), ctx.onError());
    }
}
