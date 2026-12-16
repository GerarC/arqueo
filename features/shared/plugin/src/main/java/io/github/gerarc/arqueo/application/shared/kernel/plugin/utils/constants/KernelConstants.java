package io.github.gerarc.arqueo.application.shared.kernel.plugin.utils.constants;

/** Constants of the kernel. */
public final class KernelConstants {

    private KernelConstants() {
    }

    /** How many events deep a chain may go (an event published by a listener of an event ...); deeper ones are dropped. */
    public static final int MAX_EVENT_DEPTH = 3;

    /** The id under which the host program offers its own services; every plugin may use them. */
    public static final String HOST_ID = "host";

    /** Name of the logger of the kernel. */
    public static final String LOGGER_NAME = "arqueo.kernel";
}
