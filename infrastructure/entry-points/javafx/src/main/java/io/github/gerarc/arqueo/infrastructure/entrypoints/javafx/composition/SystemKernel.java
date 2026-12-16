package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition;

import io.github.gerarc.arqueo.kernel.plugin.PluginKernel;
import io.github.gerarc.arqueo.kernelapi.plugin.model.PluginState;

/** Starts the kernel with the system plugins found on the class path. */
final class SystemKernel {

    private static final System.Logger LOG = System.getLogger(SystemKernel.class.getName());

    private SystemKernel() {
    }

    /** Discovers and starts every bundled plugin; one that fails is logged and the rest keep running. */
    static PluginKernel start() {
        PluginKernel kernel = new PluginKernel();
        kernel.discover(SystemKernel.class.getClassLoader());
        kernel.startAll().stream()
                .filter(status -> status.state() != PluginState.RUNNING)
                .forEach(status -> LOG.log(System.Logger.Level.ERROR, "System plugin {0} is {1}: {2} {3}",
                        status.id(), status.state(), status.reason(), status.detail()));
        return kernel;
    }
}
