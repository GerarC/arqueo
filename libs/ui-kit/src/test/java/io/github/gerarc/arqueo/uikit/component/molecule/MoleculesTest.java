package io.github.gerarc.arqueo.uikit.component.molecule;

import io.github.gerarc.arqueo.uikit.component.molecule.utils.DateRangePreset;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import io.github.gerarc.arqueo.uikit.util.motion.Motion;
import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** The behaviour of the molecules that used to break: late titles, empty menus, mismatched lists, ordering of dates. */
class MoleculesTest {

    @BeforeAll
    static void startToolkit() throws InterruptedException {
        CountDownLatch started = new CountDownLatch(1);
        try {
            Platform.startup(started::countDown);
        } catch (IllegalStateException alreadyRunning) {
            started.countDown();
        }
        started.await();
    }

    @Test
    void aCardShowsItsHeaderWhenTheTitleOrAnActionComesAfterConstruction() {
        Card card = new Card(null, new Label("body"));
        assertThat(card.getStyleClass()).contains("uk-card-plain");
        assertThat(card.getChildren().getFirst().isManaged()).isFalse();

        card.titleProperty().set("Late title");
        assertThat(card.getStyleClass()).doesNotContain("uk-card-plain");
        assertThat(card.getChildren().getFirst().isManaged()).isTrue();

        Card withAction = new Card(null, new Label("body")).action(new Button("go"));
        assertThat(withAction.getChildren().getFirst().isManaged()).isTrue();
    }

    @Test
    void aPageHeaderShowsASubtitleSetLater() {
        PageHeader header = new PageHeader("Title");
        Label subtitle = (Label) ((javafx.scene.layout.VBox) header.getChildren().getFirst()).getChildren().get(1);
        assertThat(subtitle.isManaged()).isFalse();

        header.subtitleProperty().set("Now there is one");
        assertThat(subtitle.isManaged()).isTrue();
    }

    @Test
    void aNavMenuBuiltEmptyStillSelectsExactlyOneItem() {
        NavMenu<String> menu = new NavMenu<>(List.of(), item -> item);
        menu.add("a");
        menu.add("b");
        assertThat(menu.getSelected()).isEqualTo("a");

        menu.select("b");
        menu.remove("b");
        assertThat(menu.getSelected()).isEqualTo("a");
    }

    @Test
    void aSegmentedToggleCanBeClearedAndChosenAgain() {
        SegmentedToggle<String> toggle = new SegmentedToggle<>(List.of("x", "y"), item -> item);
        assertThat(toggle.getSelected()).isEqualTo("x");

        toggle.clearSelection();
        assertThat(toggle.getSelected()).isNull();
        toggle.setSelected("y");
        assertThat(toggle.getSelected()).isEqualTo("y");
    }

    @Test
    void aLegendRejectsMismatchedListsAndIgnoresUnknownIndexes() {
        ChartLegend legend = new ChartLegend();

        assertThatThrownBy(() -> legend.setEntries(List.of("a", "b"), List.<String[]>of(new String[] {"s0"})))
                .isInstanceOf(IllegalArgumentException.class);
        legend.setEntries(List.of("a"), List.<String[]>of(new String[] {"s0"}));
        legend.setHidden(5, true);
        legend.setHidden(-1, true);
    }

    @Test
    void aDoubleClickOrShiftEnterKeepsOnlyOneSeries() {
        ChartLegend legend = new ChartLegend();
        boolean[] hidden = new boolean[3];
        legend.setOnEntryClick(index -> {
            hidden[index] = !hidden[index];
            legend.setHidden(index, hidden[index]);
        });
        legend.setEntries(List.of("a", "b", "c"),
                List.<String[]>of(new String[] {"s0"}, new String[] {"s1"}, new String[] {"s2"}));

        legend.getChildren().get(1).fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ENTER, true, false, false, false));

        assertThat(hidden).containsExactly(true, false, true);
    }

    @Test
    void aFormRowKeepsItsMessageLineAndGoesBackToTheHintAfterAnError() {
        Label field = new Label();
        FormRow row = new FormRow("Amount", field, "A number");
        Label message = (Label) row.getChildren().getLast();
        assertThat(message.getText()).isEqualTo("A number");

        row.setError("Not a number");
        assertThat(message.getText()).isEqualTo("Not a number");
        row.setHint("Another hint");
        assertThat(message.getText()).isEqualTo("Not a number");
        row.setError(null);
        assertThat(message.getText()).isEqualTo("Another hint");
        assertThat(message.isManaged()).isTrue();
    }

    @Test
    void aDateRangeInTheWrongOrderIsFlaggedAndPresetsStayInsideTheBounds() {
        DateRangePicker picker = new DateRangePicker("from", "to", "clear");
        picker.fromProperty().set(LocalDate.of(2026, 5, 10));
        picker.toProperty().set(LocalDate.of(2026, 5, 1));
        assertThat(picker.getPseudoClassStates().stream().map(Object::toString)).contains("invalid");

        picker.maxProperty().set(LocalDate.of(2026, 2, 15));
        picker.apply(DateRangePreset.THIS_MONTH, LocalDate.of(2026, 2, 10));
        assertThat(picker.fromProperty().get()).isEqualTo(LocalDate.of(2026, 2, 1));
        assertThat(picker.toProperty().get()).isEqualTo(LocalDate.of(2026, 2, 15));
        assertThat(picker.getPseudoClassStates().stream().map(Object::toString)).doesNotContain("invalid");
    }

    @Test
    void theQuickRangesCoverMonthYearAndTheLastThirtyDays() {
        LocalDate today = LocalDate.of(2026, 2, 10);

        assertThat(DateRangePreset.THIS_MONTH.range(today)).containsExactly(LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 28));
        assertThat(DateRangePreset.LAST_MONTH.range(today)).containsExactly(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31));
        assertThat(DateRangePreset.LAST_MONTH.range(LocalDate.of(2026, 1, 15)))
                .containsExactly(LocalDate.of(2025, 12, 1), LocalDate.of(2025, 12, 31));
        assertThat(DateRangePreset.LAST_30_DAYS.range(today)).containsExactly(LocalDate.of(2026, 1, 12), today);
        assertThat(DateRangePreset.LAST_YEAR.range(today)).containsExactly(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31));
    }

    @Test
    void whenToastsPileUpTheOldestOneThatIsNotAnErrorGoesFirst() {
        Motion.setReduced(true);
        try {
            ToastHost host = new ToastHost();
            host.show("an error", Tone.DANGER);
            for (int i = 0; i < 4; i++) {
                host.show("info " + i, Tone.INFO);
            }

            List<String> messages = new ArrayList<>();
            host.getChildren().forEach(node -> messages.add(((Banner) node).messageProperty().get()));
            assertThat(messages).containsExactly("an error", "info 1", "info 2", "info 3");
        } finally {
            Motion.setReduced(false);
        }
    }

    @Test
    void aBannerChangesToneAndEnterSearchesAtOnce() {
        Banner banner = new Banner(Tone.INFO, "text");
        banner.toneProperty().set(Tone.DANGER);
        assertThat(banner.getStyleClass()).contains("uk-tone-danger").doesNotContain("uk-tone-info");

        SearchField field = new SearchField("search");
        field.setText("abc");
        field.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ENTER, false, false, false, false));
        assertThat(field.debouncedTextProperty().get()).isEqualTo("abc");
        field.clearNow();
        assertThat(field.getText()).isEmpty();
    }
}
