package io.github.gerarc.arqueo.domain.importing.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DocumentRejectionTest {

    private static final String HASH = "d".repeat(64);
    private static final Instant AT = Instant.parse("2026-06-02T08:30:00Z");

    @Test
    void aFailedOrUnsupportedDocumentCanBeRejected() {
        DocumentRejection failed = new DocumentRejection(HASH, DocumentStatus.FAILED,
                "statement.parse.layoutChanged", Map.of("page", "1", "line", "4"), AT);
        DocumentRejection unsupported = new DocumentRejection(HASH, DocumentStatus.UNSUPPORTED,
                "statement.unsupported", Map.of(), AT);

        assertThat(failed.status()).isEqualTo(DocumentStatus.FAILED);
        assertThat(unsupported.status()).isEqualTo(DocumentStatus.UNSUPPORTED);
    }

    @Test
    void aRejectionCannotBeImported() {
        assertThatThrownBy(() -> new DocumentRejection(HASH, DocumentStatus.IMPORTED, "x", Map.of(), AT))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void paramsAreCopiedAndCannotBeChangedAfterwards() {
        Map<String, String> params = new HashMap<>(Map.of("attempts", "2"));
        DocumentRejection rejection = new DocumentRejection(HASH, DocumentStatus.FAILED, "pdf.extraction.X",
                params, AT);

        params.put("fileName", "statement.pdf");

        assertThat(rejection.params()).containsOnlyKeys("attempts");
        assertThatThrownBy(() -> rejection.params().put("other", "1"))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void fileNameAndPathParametersAreDroppedOnConstruction() {
        Map<String, String> params = new HashMap<>(Map.of("attempts", "2"));
        params.put("fileName", "statement.pdf");
        params.put("path", "documents/statement.pdf");
        params.put("file", "statement.pdf");

        DocumentRejection rejection = new DocumentRejection(HASH, DocumentStatus.FAILED, "pdf.extraction.X",
                params, AT);

        assertThat(rejection.params()).containsOnlyKeys("attempts");
    }

    @Test
    void pathLikeValuesAreDroppedOnConstruction() {
        Map<String, String> params = new HashMap<>();
        params.put("windows", "C:\\Users\\Ejemplo\\statement.pdf");
        params.put("unix", "/home/ejemplo/statement.txt");
        params.put("relative", "../downloads/extracto");
        params.put("home", "~/Documents/extracto");
        params.put("pdfName", "Extracto Ejemplo.PDF");
        params.put("page", "3");

        DocumentRejection rejection = new DocumentRejection(HASH, DocumentStatus.UNSUPPORTED, "statement.unsupported",
                params, AT);

        assertThat(rejection.params()).isEqualTo(Map.of("page", "3"));
    }

    @Test
    void rejectsMissingParts() {
        assertThatThrownBy(() -> new DocumentRejection(null, DocumentStatus.FAILED, "code", Map.of(), AT))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new DocumentRejection(HASH, null, "code", Map.of(), AT))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new DocumentRejection(HASH, DocumentStatus.FAILED, null, Map.of(), AT))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new DocumentRejection(HASH, DocumentStatus.FAILED, "code", Map.of(), null))
                .isInstanceOf(NullPointerException.class);
    }
}
