package io.github.gerarc.arqueo.kernel.plugin;

import io.github.gerarc.arqueo.kernelapi.extension.model.ExtensionPoint;
import io.github.gerarc.arqueo.kernelapi.extension.spi.ContributionListener;
import io.github.gerarc.arqueo.kernelapi.plugin.exception.KernelException;
import io.github.gerarc.arqueo.kernelapi.plugin.model.PluginDescriptor;
import io.github.gerarc.arqueo.kernelapi.plugin.model.PluginState;
import io.github.gerarc.arqueo.kernelapi.plugin.model.PluginStatus;
import io.github.gerarc.arqueo.kernelapi.plugin.model.TrustLevel;
import io.github.gerarc.arqueo.kernelapi.service.spi.ServicePolicy;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static io.github.gerarc.arqueo.kernelapi.plugin.utils.constants.KernelErrorCodes.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PluginKernelTest {

    private static final ExtensionPoint<String> WORDS = new ExtensionPoint<>("test.word", String.class);

    private static PluginDescriptor system(String id) {
        return PluginDescriptor.system(id, "1", id);
    }

    private static Map<String, PluginStatus> byId(List<PluginStatus> statuses) {
        return statuses.stream().collect(Collectors.toMap(PluginStatus::id, Function.identity()));
    }

    @Test
    void startsPluginsAfterWhatTheyRequireAndAfterPresentOptionalOnes() {
        List<String> journal = TestPlugin.newJournal();
        try (PluginKernel kernel = new PluginKernel()) {
            kernel.register(TestPlugin.of(system("ui").requiring("domain").using("export", "absent"), journal));
            kernel.register(TestPlugin.of(system("export"), journal));
            kernel.register(TestPlugin.of(system("domain"), journal));
            kernel.startAll();
        }
        assertThat(journal).containsExactly("start export", "start domain", "start ui", "stop ui", "stop domain", "stop export");
    }

    @Test
    void aMissingRequirementFailsThatPluginAndItsDependentsOnly() {
        List<String> journal = TestPlugin.newJournal();
        PluginKernel kernel = new PluginKernel();
        kernel.register(TestPlugin.of(system("a").requiring("ghost"), journal));
        kernel.register(TestPlugin.of(system("b").requiring("a"), journal));
        kernel.register(TestPlugin.of(system("c"), journal));
        Map<String, PluginStatus> status = byId(kernel.startAll());
        assertThat(status.get("a").reason()).isEqualTo(MISSING_DEPENDENCY);
        assertThat(status.get("b").reason()).isEqualTo(DEPENDENCY_FAILED);
        assertThat(status.get("c").state()).isEqualTo(PluginState.RUNNING);
        assertThat(journal).containsExactly("start c");
    }

    @Test
    void aCycleFailsEveryPluginInIt() {
        PluginKernel kernel = new PluginKernel();
        kernel.register(TestPlugin.of(system("a").requiring("b"), TestPlugin.newJournal()));
        kernel.register(TestPlugin.of(system("b").requiring("a"), TestPlugin.newJournal()));
        assertThat(kernel.startAll()).allSatisfy(s -> assertThat(s.reason()).isEqualTo(DEPENDENCY_CYCLE));
    }

    @Test
    void aFailedStartRemovesWhatThePluginRegisteredAndFailsItsDependents() {
        List<String> journal = TestPlugin.newJournal();
        PluginKernel kernel = new PluginKernel();
        kernel.register(new TestPlugin(system("a"), journal, ctx -> {
            ctx.provide(Greeter.class, () -> "hi");
            ctx.contribute(WORDS, "from-a");
            throw new IllegalStateException("boom");
        }));
        kernel.register(TestPlugin.of(system("b").requiring("a"), journal));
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
        kernel.register(new TestPlugin(system("a"), journal, ctx -> ctx.provide(Greeter.class, () -> "hi")));
        kernel.register(TestPlugin.of(system("b").requiring("a"), journal));
        kernel.startAll();
        List<PluginStatus> stopped = kernel.stop("a");
        assertThat(stopped).extracting(PluginStatus::id).containsExactly("b", "a");
        assertThatThrownBy(() -> kernel.service(Greeter.class)).isInstanceOf(KernelException.class);
        assertThat(kernel.start("b").state()).isEqualTo(PluginState.RUNNING);
        assertThat(kernel.service(Greeter.class).greet()).isEqualTo("hi");
    }

    @Test
    void aServiceIsTypedAndOnlyReachableFromAPluginThatNamesItsProvider() {
        List<String> seen = new ArrayList<>();
        PluginKernel kernel = new PluginKernel();
        kernel.register(new TestPlugin(system("provider"), TestPlugin.newJournal(), ctx -> ctx.provide(Greeter.class, () -> "hello")));
        kernel.register(new TestPlugin(system("friend").requiring("provider"), TestPlugin.newJournal(),
                ctx -> seen.add(ctx.service(Greeter.class).greet())));
        kernel.register(new TestPlugin(system("stranger"), TestPlugin.newJournal(), ctx -> ctx.service(Greeter.class)));
        Map<String, PluginStatus> status = byId(kernel.startAll());
        assertThat(seen).containsExactly("hello");
        assertThat(status.get("stranger").state()).isEqualTo(PluginState.FAILED);
        assertThat(status.get("stranger").detail()).contains(SERVICE_NOT_DECLARED);
    }

    @Test
    void twoPluginsCannotProvideTheSameService() {
        PluginKernel kernel = new PluginKernel();
        kernel.register(new TestPlugin(system("one"), TestPlugin.newJournal(), ctx -> ctx.provide(Greeter.class, () -> "1")));
        kernel.register(new TestPlugin(system("two"), TestPlugin.newJournal(), ctx -> ctx.provide(Greeter.class, () -> "2")));
        Map<String, PluginStatus> status = byId(kernel.startAll());
        assertThat(status.get("two").detail()).contains(SERVICE_DUPLICATE);
        assertThat(kernel.service(Greeter.class).greet()).isEqualTo("1");
    }

    @Test
    void userPluginsAreDeniedWithoutAPolicyAndGetTheGuardedServiceWithOne() {
        PluginDescriptor user = new PluginDescriptor("user", "1", "user", TrustLevel.USER, List.of("provider"), List.of());
        List<String> seen = new ArrayList<>();
        PluginKernel kernel = new PluginKernel();
        kernel.register(new TestPlugin(system("provider"), TestPlugin.newJournal(), ctx -> ctx.provide(Greeter.class, () -> "plain")));
        kernel.register(new TestPlugin(user, TestPlugin.newJournal(), ctx -> seen.add(ctx.service(Greeter.class).greet())));
        assertThat(byId(kernel.startAll()).get("user").detail()).contains(SERVICE_DENIED);

        kernel.setServicePolicy(TrustLevel.USER, new ServicePolicy() {
            @Override
            public <T> T apply(PluginDescriptor caller, Class<T> type, T service) {
                return type.cast(((Greeter) () -> "guarded " + ((Greeter) service).greet()));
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
        kernel.register(new TestPlugin(system("owner").using("early"), TestPlugin.newJournal(),
                ctx -> ctx.onContributions(WORDS, new ContributionListener<>() {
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
        kernel.register(new TestPlugin(system("bad"), TestPlugin.newJournal(), ctx -> ctx.subscribe(String.class, e -> {
            throw new IllegalStateException("subscriber failed");
        })));
        kernel.register(new TestPlugin(system("echo"), TestPlugin.newJournal(), ctx -> ctx.subscribe(String.class, e -> {
            seen.add(e);
            ctx.publish(e + "!");
        })));
        kernel.startAll();
        kernel.publish("go");
        assertThat(seen).containsExactly("go", "go!", "go!!");
    }
}
