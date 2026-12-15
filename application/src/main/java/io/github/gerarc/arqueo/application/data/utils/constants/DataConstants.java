package io.github.gerarc.arqueo.application.data.utils.constants;

import java.time.LocalDate;

/** Constants of the data catalog use cases. */
public final class DataConstants {

    private DataConstants() {
    }

    /** The most rows one query returns, whatever its limit says. */
    public static final int MAX_ROWS = 5_000;

    /** Name of the movement entity. */
    public static final String ENTITY_MOVEMENT = "movement";

    /** Name of the category entity. */
    public static final String ENTITY_CATEGORY = "category";

    /** Name of the account entity. */
    public static final String ENTITY_ACCOUNT = "account";

    /** Name of the statement entity. */
    public static final String ENTITY_STATEMENT = "statement";

    /** Name of the internal transfer entity. */
    public static final String ENTITY_TRANSFER = "transfer";

    /** Records one plugin may keep in all its collections. */
    public static final int MAX_PLUGIN_RECORDS = 10_000;

    /** Longest value of a plugin record field. */
    public static final int MAX_PLUGIN_VALUE_LENGTH = 10_000;

    /** What a collection, a record id and a field name of a plugin's own data may be. */
    public static final String PLUGIN_NAME_PATTERN = "[A-Za-z0-9._-]{1,100}";

    /** The actor of changes made by the application itself. */
    public static final String APP_ACTOR = "app";

    /** Writes one plugin may make in a minute. */
    public static final int MAX_WRITES_PER_MINUTE = 600;

    /** Name of the income tax entry entity. */
    public static final String ENTITY_TAX_ENTRY = "taxEntry";

    /** Name of the classification rule entity. */
    public static final String ENTITY_RULE = "rule";

    /** First day of the range that stands for "every movement". */
    public static final LocalDate EARLIEST_DAY = LocalDate.of(1900, 1, 1);

    /** Last day of the range that stands for "every movement". */
    public static final LocalDate LATEST_DAY = LocalDate.of(2999, 12, 31);
}
