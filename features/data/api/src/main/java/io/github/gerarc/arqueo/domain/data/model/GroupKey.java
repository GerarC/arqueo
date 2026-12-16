package io.github.gerarc.arqueo.domain.data.model;

import java.util.Objects;

/**
 * One key rows are grouped by.
 *
 * @param field  the field
 * @param bucket for a date field, how to cut it ({@code NONE} for any other field)
 */
public record GroupKey(String field, DateBucket bucket) {

    public GroupKey {
        Objects.requireNonNull(field, "field");
        Objects.requireNonNull(bucket, "bucket");
    }

    public static GroupKey of(String field) {
        return new GroupKey(field, DateBucket.NONE);
    }
}
