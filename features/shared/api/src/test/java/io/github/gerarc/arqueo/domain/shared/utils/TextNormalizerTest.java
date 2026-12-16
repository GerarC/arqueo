package io.github.gerarc.arqueo.domain.shared.utils;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TextNormalizerTest {

    @Test
    void ignoresAccentsCaseSpacesAndPunctuation() {
        assertThat(TextNormalizer.key("PÁGINA:")).isEqualTo("PAGINA");
        assertThat(TextNormalizer.key("Descripción")).isEqualTo("DESCRIPCION");
        assertThat(TextNormalizer.key("DCTO.")).isEqualTo("DCTO");
        assertThat(TextNormalizer.key("FIN ESTADO  DE CUENTA")).isEqualTo("FINESTADODECUENTA");
    }

    @Test
    void findsLabelsSplitByStraySpaces() {
        assertThat(TextNormalizer.key("adm inistradora")).isEqualTo(TextNormalizer.key("administradora"));
    }

    @Test
    void joinsWordsBeforeNormalizing() {
        assertThat(TextNormalizer.key(List.of("SALDO", "ANTERIOR"))).isEqualTo("SALDOANTERIOR");
    }
}
