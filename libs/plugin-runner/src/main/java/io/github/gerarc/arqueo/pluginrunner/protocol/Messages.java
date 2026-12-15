package io.github.gerarc.arqueo.pluginrunner.protocol;

/** Names of the messages and of their fields. One message is one JSON object on one line. */
public final class Messages {

    /** Arqueo to plugin: the permissions and scopes it was granted. */
    public static final String HELLO = "hello";
    /** Plugin to Arqueo: a widget the plugin adds. */
    public static final String CONTRIBUTE = "contribute";
    /** Plugin to Arqueo: {@code register} returned, nothing more will be contributed. */
    public static final String REGISTERED = "registered";
    /** Plugin to Arqueo: {@code register} threw. */
    public static final String FAILED = "failed";
    /** Arqueo to plugin: exit now. */
    public static final String STOP = "stop";
    /** Plugin to Arqueo, with an id: {@code QueryDataServicePort.entities}. */
    public static final String ENTITIES = "entities";
    /** Plugin to Arqueo, with an id: {@code QueryDataServicePort.query}. */
    public static final String QUERY = "query";
    /** Plugin to Arqueo, with an id: {@code SaveDataServicePort.save}. */
    public static final String SAVE = "save";

    public static final String ID = "id";
    public static final String METHOD = "method";
    public static final String PARAMS = "params";
    public static final String RESULT = "result";
    public static final String ERROR = "error";
    public static final String ERROR_TYPE = "type";
    public static final String ERROR_CODE = "code";
    public static final String ERROR_MESSAGE = "message";
    public static final String PERMISSIONS = "permissions";
    public static final String SCOPES = "scopes";

    private Messages() {
    }
}
