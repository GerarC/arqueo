package io.github.gerarc.arqueo.tools.fixtures.utils.constants;

import tools.jackson.databind.json.JsonMapper;

/** Constants of {@link FixtureJson}. */
public final class FixtureJsonConstants {

    private FixtureJsonConstants() {
    }

    public static final JsonMapper MAPPER = JsonMapper.builder().build();
}
