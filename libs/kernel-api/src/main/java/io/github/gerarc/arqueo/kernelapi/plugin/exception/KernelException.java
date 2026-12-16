package io.github.gerarc.arqueo.kernelapi.plugin.exception;

/** A failure of the kernel: a stable code (see KernelErrorCodes) and a detail for the log. */
@SuppressWarnings("serial")
public class KernelException extends RuntimeException {

    private final String code;

    public KernelException(String code, String detail) {
        super(code + ": " + detail);
        this.code = code;
    }

    public String code() {
        return code;
    }
}
