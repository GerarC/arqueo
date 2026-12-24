package io.github.gerarc.arqueo.application.shared.usecase;

import io.github.gerarc.arqueo.domain.shared.api.Events;
import io.github.gerarc.arqueo.domain.shared.model.ExtensionPoint;
import io.github.gerarc.arqueo.domain.shared.spi.ContributionListener;
import io.github.gerarc.arqueo.domain.shared.exception.KernelException;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.model.PluginState;
import io.github.gerarc.arqueo.domain.shared.model.PluginStatus;
import io.github.gerarc.arqueo.domain.shared.model.TrustLevel;
import io.github.gerarc.arqueo.domain.shared.spi.ServicePolicy;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static io.github.gerarc.arqueo.domain.shared.utils.constants.KernelErrorCodes.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PluginKernelTest {

    private static final ExtensionPoint<String> WORDS = new ExtensionPoint<>("test.word", String.class);

    private static PluginDescriptor system(String id) {
        return PluginDescriptor.system(id, "1", id);
    }

    private static <T> TestPlugin needing(String id, Class<T> type, List<String> journal) {
        return new TestPlugin(system(id), journal, registry -> registry.onStart(type, value -> { }));
    }

    private static Map<String, PluginStatus> byId(List<PluginStatus> statuses) {
        return statuses.stream().collect(Collectors.toMap(PluginStatus::id, Function.identity()));
    }

    @Test
    void startsAPluginAfterTheOneThatProvidesWhatItNeeds() {
        List<String> journal = TestPlugin.newJournal();
        try (PluginKernel kernel = new PluginKernel()) {
            kernel.register(needing("ui", Greeter.class, journal));
            kernel.register(new TestPlugin(system("domain"), journal, r -> r.provide(Greeter.class).instance(() -> "hi")));
            kernel.startAll();
        }
        assertThat(journal).containsExactly("start domain", "start ui", "stop ui", "stop domain");
    }

    @Test
    void aMissingTypeFailsThatPluginAndItsDependentsOnly() {
        List<String> journal = TestPlugin.newJournal();
        PluginKernel kernel = new PluginKernel();
        kernel.register(new TestPlugin(system("a"), journal, r -> r.provide(Runnable.class)
                .from(Greeter.class, greeter -> () -> { })));
        kernel.register(needing("b", Runnable.class, journal));
        kernel.register(TestPlugin.of(system("c"), journal));

        Map<String, PluginStatus> status = byId(kernel.startAll());

        assertThat(status.get("a").reason()).isEqualTo(MISSING_DEPENDENCY);
        assertThat(status.get("a").detail()).contains(Greeter.class.getName());
        assertThat(status.get("b").reason()).isEqualTo(DEPENDENCY_FAILED);
        assertThat(status.get("c").state()).isEqualTo(PluginState.RUNNING);
        assertThat(journal).containsExactly("start c");
    }

    @Test
    void aCycleFailsEveryPluginInIt() {
        PluginKernel kernel = new PluginKernel();
        kernel.register(new TestPlugin(system("a"), TestPlugin.newJournal(),
                r -> r.provide(Runnable.class).from(Greeter.class, greeter -> () -> { })));
        kernel.register(new TestPlugin(system("b"), TestPlugin.newJournal(),
                r -> r.provide(Greeter.class).from(Runnable.class, run -> () -> "hi")));

        assertThat(kernel.startAll()).allSatisfy(s -> assertThat(s.reason()).isEqualTo(DEPENDENCY_CYCLE));
    }

    @Test
    void aFailedStartRemovesWhatThePluginRegisteredAndFailsItsDependents() {
        List<String> journal = TestPlugin.newJournal();
        PluginKernel kernel = new PluginKernel();
        kernel.register(new TestPlugin(system("a"), journal, ctx -> {
            ctx.provide(Greeter.class).instance(() -> "hi");
            ctx.contribute(WORDS, "from-a");
            ctx.onStart(Greeter.class, greeter -> {
                throw new IllegalStateException("boom");
            });
        }));
        kernel.register(needing("b", Greeter.class, journal));
        Map<String, PluginStatus> status = byId(kernel.startAll());
        assertThat(status.get("a").reason()).isEqualTo(START_FAILED);
        assertThat(status.get("b").reason()).isEqualTo(DEPENDENCY_FAILED);
        assertThat(kernel.contributions(WORDS)).isEmpty();
        assertThatThrownBy(() -> kernel.service(Greeter.class)).isInstanceOf(KernelException.class);
    }

    @Test
    void stoppingAPluginStopsItsDependentsFirstAndRemovesItsServices() {
        List<String> journal = TestPlugin.newJournal();
        PluginKernel kernel = new PluginKernel();
        kernel.register(new TestPlugin(system("a"), journal, ctx -> ctx.provide(Greeter.class).instance(() -> "hi")));
        kernel.register(needing("b", Greeter.class, journal));
        kernel.startAll();
        List<PluginStatus> stopped = kernel.stop("a");
        assertThat(stopped).extracting(PluginStatus::id).containsExactly("b", "a");
        assertThatThrownBy(() -> kernel.service(Greeter.class)).isInstanceOf(KernelException.class);
        assertThat(kernel.start("b").state()).isEqualTo(PluginState.RUNNING);
        assertThat(kernel.service(Greeter.class).greet()).isEqualTo("hi");
    }

    @Test
    void aPrivatePartIsBuiltFromOthersAndIsNotOfferedToThem() {
        List<String> seen = new ArrayList<>();
        PluginKernel kernel = new PluginKernel();
        kernel.register(new TestPlugin(system("provider"), TestPlugin.newJournal(), ctx -> {
            ctx.bind(StringBuilder.class).from(() -> new StringBuilder("hel"));
            ctx.provide(Greeter.class).from(StringBuilder.class, start -> () -> start + "lo");
        }));
        kernel.register(new TestPlugin(system("friend"), TestPlugin.newJournal(),
                ctx -> ctx.onStart(Greeter.class, greeter -> seen.add(greeter.greet()))));

        kernel.startAll();

        assertThat(seen).containsExactly("hello");
        assertThatThrownBy(() -> kernel.service(StringBuilder.class)).isInstanceOf(KernelException.class);
    }

    @Test
    void aClassIsBuiltByItsConstructorAndAFactoryAddsTheArgumentsOfTheCall() {
        ExtensionPoint<Integer> numbers = new ExtensionPoint<>("test.number", Integer.class);
        ExtensionPoint<GreeterFactory> factories = new ExtensionPoint<>("test.factory", GreeterFactory.class);
        PluginKernel kernel = new PluginKernel();
        kernel.register(new TestPlugin(system("app"), TestPlugin.newJournal(), r -> {
            r.collect(numbers);
            r.bind(StringBuilder.class).from(() -> new StringBuilder("you"));
            r.provide(Greeter.class).with(Greeting.class);
            r.contribute(factories).creating(PunctuatedGreeter.class);
        }));
        kernel.register(new TestPlugin(system("late"), TestPlugin.newJournal(), r -> r.contribute(numbers, 7)));

        assertThat(kernel.startAll()).allSatisfy(s -> assertThat(s.state()).isEqualTo(PluginState.RUNNING));

        assertThat(kernel.contributions(factories).getFirst().create("!").greet()).isEqualTo("hello you [7]!");
    }

    @Test
    void aClassWithoutASinglePublicConstructorFailsItsPlugin() {
        PluginKernel kernel = new PluginKernel();
        kernel.register(new TestPlugin(system("bad"), TestPlugin.newJournal(),
                r -> r.bind(Object.class).with(String.class)));

        PluginStatus status = kernel.startAll().getFirst();

        assertThat(status.reason()).isEqualTo(START_FAILED);
        assertThat(status.detail()).contains(CONSTRUCTOR);
    }

    @Test
    void twoPluginsCannotProvideTheSameService() {
        PluginKernel kernel = new PluginKernel();
        kernel.register(new TestPlugin(system("one"), TestPlugin.newJournal(), ctx -> ctx.provide(Greeter.class).instance(() -> "1")));
        kernel.register(new TestPlugin(system("two"), TestPlugin.newJournal(), ctx -> ctx.provide(Greeter.class).instance(() -> "2")));
        Map<String, PluginStatus> status = byId(kernel.startAll());
        assertThat(status.get("two").detail()).contains(SERVICE_DUPLICATE);
        assertThat(kernel.service(Greeter.class).greet()).isEqualTo("1");
    }

    @Test
    void userPluginsAreDeniedWithoutAPolicyAndGetTheGuardedServiceWithOne() {
        PluginDescriptor user = new PluginDescriptor("user", "1", "user", TrustLevel.USER);
        List<String> seen = new ArrayList<>();
        PluginKernel kernel = new PluginKernel();
        kernel.register(new TestPlugin(system("provider"), TestPlugin.newJournal(), ctx -> ctx.provide(Greeter.class).instance(() -> "plain")));
        kernel.register(new TestPlugin(user, TestPlugin.newJournal(), ctx -> ctx.onStart(Greeter.class, greeter -> seen.add(greeter.greet()))));
        assertThat(byId(kernel.startAll()).get("user").detail()).contains(SERVICE_DENIED);

        kernel.setServicePolicy(TrustLevel.USER, new ServicePolicy() {
            @Override
            public <T> T apply(PluginDescriptor caller, Class<T> type, T service) {
                if (!(service instanceof Greeter greeter)) {
                    return service;
                }
                return type.cast((Greeter) () -> "guarded " + greeter.greet());
            }
        });
        assertThat(kernel.start("user").state()).isEqualTo(PluginState.RUNNING);
        assertThat(seen).containsExactly("guarded plain");
    }

    @Test
    void theOwnerOfAnExtensionPointSeesContributionsFromTheStartAndTheirRemoval() {
        List<String> seen = new ArrayList<>();
        PluginKernel kernel = new PluginKernel();
        kernel.register(new TestPlugin(system("early"), TestPlugin.newJournal(), ctx -> ctx.contribute(WORDS, "early")));
        kernel.register(new TestPlugin(system("owner"), TestPlugin.newJournal(),
                ctx -> ctx.listen(WORDS, new ContributionListener<>() {
                    @Override
                    public void added(String c) {
                        seen.add("+" + c);
                    }

                    @Override
                    public void removed(String c) {
                        seen.add("-" + c);
                    }
                })));
        kernel.register(new TestPlugin(system("late"), TestPlugin.newJournal(), ctx -> ctx.contribute(WORDS, "late")));
        kernel.startAll();
        assertThat(kernel.contributions(WORDS)).containsExactly("early", "late");
        kernel.stop("late");
        assertThat(seen).containsExactly("+early", "+late", "-late");
        assertThat(kernel.contributions(WORDS)).containsExactly("early");
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void aContributionOfTheWrongTypeIsRejected() {
        PluginKernel kernel = new PluginKernel();
        ExtensionPoint raw = WORDS;
        kernel.register(new TestPlugin(system("bad"), TestPlugin.newJournal(), ctx -> ctx.contribute(raw, 42)));
        assertThat(kernel.startAll().get(0).detail()).contains(CONTRIBUTION_TYPE);
    }

    @Test
    void eventsReachSubscribersAFailingSubscriberDoesNotBreakThePublisherAndChainsStopAtDepthThree() {
        List<String> seen = new ArrayList<>();
        PluginKernel kernel = new PluginKernel();
        kernel.register(new TestPlugin(system("bad"), TestPlugin.newJournal(), ctx -> ctx.onStart(Events.class, events -> events.subscribe(String.class, e -> {
            throw new IllegalStateException("subscriber failed");
        }))));
        kernel.register(new TestPlugin(system("echo"), TestPlugin.newJournal(), ctx -> ctx.onStart(Events.class, events -> events.subscribe(String.class, e -> {
            seen.add(e);
            kernel.publish(e + "!");
        }))));
        kernel.startAll();
        kernel.publish("go");
        assertThat(seen).containsExactly("go", "go!", "go!!");
    }
}
