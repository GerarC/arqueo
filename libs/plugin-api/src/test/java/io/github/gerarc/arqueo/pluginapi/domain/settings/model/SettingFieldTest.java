package io.github.gerarc.arqueo.pluginapi.domain.settings.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SettingFieldTest {

    @Test
    void aKeyThePluginStoreWouldRefuseIsRefusedWhenTheFieldIsBuilt() {
        assertThatThrownBy(() -> new SettingField("bad key!", "Label", SettingType.TEXT, "", List.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void aChoiceListsItsChoicesAndItsDefaultIsOneOfThem() {
        assertThatThrownBy(() -> new SettingField("mode", "Mode", SettingType.CHOICE, "a", List.of()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new SettingField("mode", "Mode", SettingType.CHOICE, "c", List.of("a", "b")))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
