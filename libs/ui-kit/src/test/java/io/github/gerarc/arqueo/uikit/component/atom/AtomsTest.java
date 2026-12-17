package io.github.gerarc.arqueo.uikit.component.atom;

import io.github.gerarc.arqueo.uikit.component.molecule.Figure;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.application.Platform;
import javafx.scene.layout.Region;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;

import static org.assertj.core.api.Assertions.assertThat;

/** The behaviour of the atoms that is easy to break: signs, tones, the usage bar limits and what the copy button copies. */
class AtomsTest {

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
    void anAmountIsMarkedBySignAndFollowsItsValue() {
        AmountLabel label = new AmountLabel(new BigDecimal("-5"), BigDecimal::toPlainString);

        assertThat(label.getStyleClass()).contains("uk-negative").doesNotContain("uk-positive", "uk-zero");
        label.setValue(new BigDecimal("3"));
        assertThat(label.getText()).isEqualTo("3");
        assertThat(label.getStyleClass()).contains("uk-positive").doesNotContain("uk-negative");
        label.setValue(null);
        assertThat(label.getText()).isEmpty();
        assertThat(label.getStyleClass()).contains("uk-zero");
    }

    @Test
    void aToneLabelKeepsExactlyOneToneAndAMissingToneIsNeutral() {
        Badge badge = new Badge("ok", Tone.SUCCESS);
        badge.setTone(Tone.DANGER);

        assertThat(badge.getStyleClass()).contains(Tone.DANGER.styleClass()).doesNotContain(Tone.SUCCESS.styleClass());
        assertThat(new DeltaChip("+1%", null).getStyleClass()).contains(Tone.NEUTRAL.styleClass());
        StatusDot dot = new StatusDot(Tone.WARNING, "Pending");
        dot.setTone(Tone.INFO);
        assertThat(dot.getStyleClass()).contains(Tone.INFO.styleClass()).doesNotContain(Tone.WARNING.styleClass());
        assertThat(dot.getAccessibleText()).isEqualTo("Pending");
    }

    @Test
    void theUsageBarFillStaysInsideTheTrackWhateverTheFraction() {
        UsageBar bar = new UsageBar(0.25, Tone.SUCCESS);
        bar.resize(200, 6);
        Region fill = (Region) bar.getChildren().getFirst();

        assertThat(fill.getPrefWidth()).isEqualTo(50);
        bar.setFraction(7);
        assertThat(fill.getPrefWidth()).isEqualTo(200);
        bar.setFraction(Double.NaN);
        assertThat(fill.getPrefWidth()).isZero();
        bar.setFraction(-1);
        assertThat(fill.getPrefWidth()).isZero();
        bar.setTone(Tone.DANGER);
        assertThat(fill.getStyleClass()).contains(Tone.DANGER.styleClass());
    }

    @Test
    void theCopyButtonCopiesTheShownTextUnlessAnotherValueIsSetAndSettingTheTextResetsIt() {
        CopyableText text = new CopyableText("shown", "hidden", "Copy");

        assertThat(text.copyValueProperty().get()).isEqualTo("hidden");
        text.setText("other");
        assertThat(text.copyValueProperty().get()).isNull();
        text.setText("a", "b");
        assertThat(text.getText()).isEqualTo("a");
        assertThat(text.copyValueProperty().get()).isEqualTo("b");
    }

    @Test
    void anEmptyHintAndAnEmptyFractionTakeNoRoom() {
        EmptyState empty = new EmptyState("Nothing", "  ");
        Figure figure = new Figure("Balance", "1,000", null);

        assertThat(empty.getChildren().get(1).isManaged()).isFalse();
        empty.setHint("Import a statement");
        assertThat(empty.getChildren().get(1).isManaged()).isTrue();
        assertThat(figure.getAccessibleText()).isEqualTo("Balance 1,000");
        figure.setFraction(".50");
        assertThat(figure.getAccessibleText()).isEqualTo("Balance 1,000.50");
    }
}
