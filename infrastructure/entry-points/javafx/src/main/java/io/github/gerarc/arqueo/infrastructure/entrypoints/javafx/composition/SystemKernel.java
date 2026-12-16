package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition;

import io.github.gerarc.arqueo.domain.shared.model.StorageLocation;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.application.shared.kernel.plugin.PluginKernel;
import io.github.gerarc.arqueo.domain.shared.model.PluginState;
import io.github.gerarc.arqueo.domain.shared.model.PluginStatus;

import java.util.List;

/** Starts the kernel with the system plugins found on the class path. */
final class SystemKernel {

    private static final System.Logger LOG = System.getLogger(SystemKernel.class.getName());

    private SystemKernel() {
    }

    /**
     * Discovers and starts every bundled plugin on top of the services this program owns. A bundled plugin that does
     * not start is a defect, so the first failure is rethrown with its original cause.
     */
    /** The same, with the objects only the running program can build (the password prompt, the user's settings...). */
    static PluginKernel start(StorageLocation storage, java.util.function.Consumer<PluginKernel> hostServices) {
        PluginKernel kernel = discovered();
        hostServices.accept(kernel);
        kernel.provideHostService(StorageLocation.class, storage);
        kernel.provideHostService(ClockPort.class, ClockPort.system());
        List<PluginStatus> failed = kernel.startAll().stream()
                .filter(status -> status.state() != PluginState.RUNNING).toList();
        failed.forEach(status -> LOG.log(System.Logger.Level.ERROR, "System plugin {0} is {1}: {2} {3}",
                status.id(), status.state(), status.reason(), status.detail()));
        if (!failed.isEmpty()) {
            // The root cause is the plugin whose own start failed; the others only depended on it.
            PluginStatus root = failed.stream().filter(status -> kernel.failureOf(status.id()).isPresent())
                    .findFirst().orElse(failed.getFirst());
            Throwable cause = kernel.failureOf(root.id()).orElse(null);
            if (cause instanceof RuntimeException runtime) {
                throw runtime;
            }
            throw new IllegalStateException("System plugin " + root.id() + " did not start: " + root.reason(), cause);
        }
        return kernel;
    }

    /** Starts only the named plugins and what they need (for tools that need no database). */
    static PluginKernel startOnly(String... pluginIds) {
        PluginKernel kernel = discovered();
        for (String id : pluginIds) {
            kernel.start(id);
        }
        return kernel;
    }

    private static PluginKernel discovered() {
        PluginKernel kernel = new PluginKernel();
        kernel.discover(SystemKernel.class.getClassLoader());
        return kernel;
    }
}
