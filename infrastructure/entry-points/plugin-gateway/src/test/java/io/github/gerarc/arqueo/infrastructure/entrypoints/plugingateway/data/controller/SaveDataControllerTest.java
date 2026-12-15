package io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.data.controller;

import io.github.gerarc.arqueo.domain.data.exception.DataQueryException;
import io.github.gerarc.arqueo.domain.data.model.SaveEntityCommand;
import io.github.gerarc.arqueo.pluginapi.domain.data.exception.DataQueryFailedException;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.SaveRequest;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.exception.PluginPermissionException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** A write needs its own scope and always carries the id of the plugin as the actor. */
class SaveDataControllerTest {

    private final List<SaveEntityCommand> saved = new ArrayList<>();

    @Test
    void withoutTheWriteScopeNothingIsSaved() {
        var plugin = new SaveDataController(command -> "id", "plugin-a", Set.of("data:movement:read"));

        assertThatThrownBy(() -> plugin.save(SaveRequest.of("movement", "m1", Map.of())))
                .isInstanceOf(PluginPermissionException.class);
        assertThat(saved).isEmpty();
    }

    @Test
    void aSaveCarriesThePluginIdAsTheActor() {
        var plugin = new SaveDataController(command -> {
            saved.add(command);
            return "m1";
        }, "plugin-a", Set.of("data:movement:write"));

        assertThat(plugin.save(SaveRequest.of("movement", "m1", Map.of("categoryId", "c")))).isEqualTo("m1");

        assertThat(saved).singleElement().satisfies(command -> {
            assertThat(command.actor()).isEqualTo("plugin-a");
            assertThat(command.values()).containsEntry("categoryId", "c");
        });
    }

    @Test
    void aRefusalOfTheApplicationComesBackAsAQueryFailureWithItsCode() {
        var plugin = new SaveDataController(command -> {
            throw new DataQueryException("data.notFound", "movement", "m9");
        }, "plugin-a", Set.of("data:movement:write"));

        assertThatThrownBy(() -> plugin.save(SaveRequest.of("movement", "m9", Map.of())))
                .isInstanceOfSatisfying(DataQueryFailedException.class,
                        e -> assertThat(e.code()).isEqualTo("data.notFound"));
    }
}
