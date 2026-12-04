package io.github.gerarc.arqueo.domain.shared.utils;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DescriptionKeyTest {

    @Test
    void digitsBecomeHashesSpacesCollapseAndTheTextIsUpperCase() {
        assertThat(DescriptionKey.of("  pago 12   tienda ejemplo 345 "))
                .isEqualTo("PAGO # TIENDA EJEMPLO #");
    }
}
