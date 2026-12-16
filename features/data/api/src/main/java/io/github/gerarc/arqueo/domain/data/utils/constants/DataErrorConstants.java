package io.github.gerarc.arqueo.domain.data.utils.constants;

/** Error codes of the data catalog; the entry points translate them. */
public final class DataErrorConstants {

    private DataErrorConstants() {
    }

    public static final String UNKNOWN_ENTITY = "data.unknownEntity";
    public static final String UNKNOWN_FIELD = "data.unknownField";
    public static final String BAD_VALUE = "data.badValue";
    public static final String BAD_AGGREGATE = "data.badAggregate";
    public static final String NOT_EDITABLE = "data.notEditable";
    public static final String RATE_LIMITED = "data.rateLimited";
    public static final String QUOTA_EXCEEDED = "data.quotaExceeded";
    public static final String NOT_FOUND = "data.notFound";
    /** The row has been changed by the user (or by the rules of the user) and the write would override it. */
    public static final String CONFLICT = "data.conflict";
    /** The batch is bigger than the user lets a plugin write without asking: it waits for the user's answer. */
    public static final String NEEDS_CONFIRMATION = "data.needsConfirmation";
    /** The query ran longer than the time a plugin's query may take. */
    public static final String TIMEOUT = "data.timeout";
}
