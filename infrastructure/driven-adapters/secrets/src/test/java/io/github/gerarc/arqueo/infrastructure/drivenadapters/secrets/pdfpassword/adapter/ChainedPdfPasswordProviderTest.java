package io.github.gerarc.arqueo.infrastructure.drivenadapters.secrets.pdfpassword.adapter;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/** All passwords here are made-up test values. */
class ChainedPdfPasswordProviderTest {

    private static ChainedPdfPasswordProvider provider(String environment, String promptAnswer) {
        return new ChainedPdfPasswordProvider(
                () -> Optional.ofNullable(environment).map(String::toCharArray),
                file -> Optional.ofNullable(promptAnswer).map(String::toCharArray));
    }

    private static java.util.List<String> asStrings(java.util.List<char[]> passwords) {
        return passwords.stream().map(String::new).toList();
    }

    @Test
    void withoutEnvironmentOrCacheThereAreNoCandidates() {
        assertThat(provider(null, null).candidates()).isEmpty();
    }

    @Test
    void environmentPasswordIsACandidate() {
        assertThat(asStrings(provider("from-env", null).candidates())).containsExactly("from-env");
    }

    @Test
    void sessionCacheComesBeforeEnvironmentAndMostRecentFirst() {
        ChainedPdfPasswordProvider provider = provider("from-env", null);
        provider.accepted("first".toCharArray());
        provider.accepted("second".toCharArray());

        assertThat(asStrings(provider.candidates())).containsExactly("second", "first", "from-env");
    }

    @Test
    void acceptedPasswordsAreNotDuplicatedAndAreMovedToTheFront() {
        ChainedPdfPasswordProvider provider = provider("from-env", null);
        provider.accepted("first".toCharArray());
        provider.accepted("second".toCharArray());
        provider.accepted("first".toCharArray());

        assertThat(asStrings(provider.candidates())).containsExactly("first", "second", "from-env");
    }

    @Test
    void environmentPasswordAlreadyInTheCacheIsNotRepeated() {
        ChainedPdfPasswordProvider provider = provider("shared", null);
        provider.accepted("shared".toCharArray());

        assertThat(asStrings(provider.candidates())).containsExactly("shared");
    }

    @Test
    void returnedCandidatesAreCopiesSoWipingThemDoesNotAffectTheCache() {
        ChainedPdfPasswordProvider provider = provider(null, null);
        provider.accepted("kept".toCharArray());

        provider.candidates().forEach(copy -> java.util.Arrays.fill(copy, '\0'));

        assertThat(asStrings(provider.candidates())).containsExactly("kept");
    }

    @Test
    void askDelegatesToThePrompterAndTreatsEmptyAnswersAsGivingUp() {
        assertThat(provider(null, "typed").ask(Path.of("any.pdf")).map(String::new)).contains("typed");
        assertThat(provider(null, "").ask(Path.of("any.pdf"))).isEmpty();
        assertThat(provider(null, null).ask(Path.of("any.pdf"))).isEmpty();
    }
}
