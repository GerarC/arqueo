package io.github.gerarc.arqueo.domain.importing.utils;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FailureParamsTest {

    @Test
    void keepsPlainParametersUnchanged() {
        Map<String, String> clean = FailureParams.sanitize(Map.of("page", "3", "line", "12", "check", "CLOSING"));

        assertThat(clean).containsOnly(Map.entry("page", "3"), Map.entry("line", "12"),
                Map.entry("check", "CLOSING"));
    }

    @Test
    void dropsParametersNamedLikeAFileOrAPathWhateverTheCase() {
        Map<String, String> clean = FailureParams.sanitize(Map.of(
                "fileName", "invented.pdf",
                "FILENAME", "invented.pdf",
                "Path", "example-folder",
                "file", "example-file",
                "page", "2"));

        assertThat(clean).containsOnlyKeys("page");
    }

    @Test
    void dropsValuesThatLookLikePaths() {
        Map<String, String> clean = FailureParams.sanitize(Map.of(
                "windows", "C:\\Users\\Example\\statement.txt",
                "windowsSlash", "D:/Example/statement.txt",
                "backslash", "folder\\inner",
                "absolute", "/var/example",
                "home", "~/example",
                "relative", "./example",
                "parent", "../example",
                "pdfName", "Invented-Statement.PDF",
                "value", "2"));

        assertThat(clean).containsOnlyKeys("value");
    }

    @Test
    void dropsNullKeysAndNullValuesInsteadOfFailing() {
        Map<String, String> params = new HashMap<>();
        params.put(null, "1");
        params.put("missing", null);
        params.put("kept", "yes");

        assertThat(FailureParams.sanitize(params)).containsOnly(Map.entry("kept", "yes"));
    }

    @Test
    void theResultIsImmutable() {
        Map<String, String> clean = FailureParams.sanitize(Map.of("page", "1"));

        assertThatThrownBy(() -> clean.put("other", "x"))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
