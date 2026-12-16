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

    /** The longest a query may run before it is stopped with {@code data.timeout}. */
    public static final java.time.Duration QUERY_TIMEOUT = java.time.Duration.ofSeconds(2);
    /** How many rows are handled between two looks at the clock of a query. */
    public static final int DEADLINE_CHECK_INTERVAL = 256;
    /** Name of the monthly budget entity. */
    public static final String ENTITY_BUDGET = "budget";
    /** Name of the entity of documents that are stored but have no statement. */
    public static final String ENTITY_DOCUMENT = "document";
    /** Name of the dataset of income, expense and net per month and currency. */
    public static final String ENTITY_SUMMARY = "summary";
    /** Name of the dataset of the days of each account that documents cover, and the gaps. */
    public static final String ENTITY_COVERAGE = "coverage";
    /** Name of the entity of a change log entry that groups a batch. */
    public static final String ENTITY_BATCH = "batch";
    /** The most changes one batch holds. */
    public static final int MAX_BATCH_SIZE = 1_000;
    /** Separates the ordinal of a change from the name of a field in the log entry of a batch. */
    public static final String BATCH_FIELD_SEPARATOR = "/";
    /** Separates the ordinal of a change from the name of its entity, id or operation in the log entry of a batch. */
    public static final String BATCH_META_SEPARATOR = "#";
    /** Name of the account entity's editable field. */
    public static final String FIELD_ALIAS = "alias";
    /** First day of the range that stands for "every movement". */
    public static final LocalDate EARLIEST_DAY = LocalDate.of(1900, 1, 1);

    /** Last day of the range that stands for "every movement". */
    public static final LocalDate LATEST_DAY = LocalDate.of(2999, 12, 31);
}
