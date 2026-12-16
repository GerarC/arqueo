package io.github.gerarc.arqueo.application.shared.kernel.plugin;

import io.github.gerarc.arqueo.domain.shared.api.PluginContext;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

import java.util.ArrayList;
import java.util.List;

/** A plugin whose start is a lambda, for the kernel tests; it records the order of starts and stops. */
final class TestPlugin implements Plugin {

    interface StartHook {
        void run(PluginContext context) throws Exception;
    }

    private final PluginDescriptor descriptor;
    private final StartHook hook;
    private final List<String> journal;

    TestPlugin(PluginDescriptor descriptor, List<String> journal, StartHook hook) {
        this.descriptor = descriptor;
        this.journal = journal;
        this.hook = hook;
    }

    static TestPlugin of(PluginDescriptor descriptor, List<String> journal) {
        return new TestPlugin(descriptor, journal, context -> {
        });
    }

    static List<String> newJournal() {
        return new ArrayList<>();
    }

    @Override
    public PluginDescriptor descriptor() {
        return descriptor;
    }

    @Override
    public void start(PluginContext context) throws Exception {
        journal.add("start " + descriptor.id());
        hook.run(context);
    }

    @Override
    public void stop() {
        journal.add("stop " + descriptor.id());
    }
}
