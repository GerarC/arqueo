package io.github.gerarc.arqueo.pluginapi.domain.data.model;

import java.util.List;

/** One entity a plugin may read and the fields of it that the plugin is allowed to see. */
public record EntityInfo(String name, List<FieldInfo> fields) {

    public EntityInfo {
        fields = List.copyOf(fields);
    }
}
