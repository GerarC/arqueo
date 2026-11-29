package io.github.gerarc.arqueo.domain.shared.utils;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class DescriptionKeyTest {

    @Test
    void digitsBecomeHashesSpacesCollapseAndTheTextIsUpperCase() {
        assertThat(DescriptionKey.of("  pago 12   tienda ejemplo 345 "))
                .isEqualTo("PAGO # TIENDA EJEMPLO #");
    }
}
