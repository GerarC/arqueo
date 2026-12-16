package io.github.gerarc.arqueo.pluginapi.domain.data.model;

/** One key rows are grouped by; {@code bucket} only applies to dates. */
public record GroupBy(String field, Bucket bucket) {

    public static GroupBy of(String field) {
        return new GroupBy(field, Bucket.NONE);
    }
}
