package io.github.gerarc.arqueo.application.shared.usecase;

import io.github.gerarc.arqueo.domain.shared.api.Events;
import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

import java.util.ArrayList;
import java.util.List;

/** A plugin whose start is a lambda, for the kernel tests; it records the order of starts and stops. */
final class TestPlugin implements Plugin {

    interface StartHook {
        void run(Registry registry);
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
        return new TestPlugin(descriptor, journal, registry -> {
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
    public void configure(Registry registry) {
        hook.run(registry);
        registry.onStart(Events.class, events -> journal.add("start " + descriptor.id()));
    }

    @Override
    public void stop() {
        journal.add("stop " + descriptor.id());
    }
}
