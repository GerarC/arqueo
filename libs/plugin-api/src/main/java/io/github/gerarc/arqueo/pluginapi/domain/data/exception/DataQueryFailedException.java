package io.github.gerarc.arqueo.pluginapi.domain.data.exception;

/** The query names something that does not exist or mixes types. The code says what, for example {@code data.unknownField}. */
public class DataQueryFailedException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String code;

    public DataQueryFailedException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String code() {
        return code;
    }
}
