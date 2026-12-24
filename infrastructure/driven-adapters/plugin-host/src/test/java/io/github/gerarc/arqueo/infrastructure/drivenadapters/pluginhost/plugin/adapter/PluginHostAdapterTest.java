package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.adapter;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model.PortGrant;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.PluginRuntimeContext;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.PluginSettingsFile;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.api.PluginSettings;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.exception.PluginPermissionException;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.PluginPermission;

import io.github.gerarc.arqueo.domain.plugin.model.PluginInfo;
import io.github.gerarc.arqueo.domain.plugin.model.PluginStatus;
import io.github.gerarc.arqueo.pluginapi.domain.account.api.ListAccountYearsServicePort;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParserContribution;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model.PluginLoadResult;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.support.PluginJars;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.ApprovalFile;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.FileHashes;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.API_VERSION;
import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.KIND_ACTION;
import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.KIND_EVENT;
import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.KIND_PARSER;
import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.KIND_THEME;
import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.KIND_VIEW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** The plugin folder adapter against small synthetic plugin JARs built on the fly. */
class PluginHostAdapterTest {

    /** Every kind of contribution has a place, and no id is taken. */
    private static final Map<String, Set<String>> NOTHING_RESERVED = Map.of(KIND_PARSER, Set.of(), KIND_ACTION,
            Set.of(), KIND_THEME, Set.of(), KIND_VIEW, Set.of(), KIND_EVENT, Set.of(), "widget", Set.of());

    private Path folder;

    @BeforeEach
    void createFolder() throws IOException {
        // The approvals live next to the plugins folder, so each test gets its own parent.
        folder = Files.createDirectories(Files.createTempDirectory("arqueo-plugin-host-test").resolve("plugins"));
    }

    /** Best effort: on Windows a JAR that a class loader still holds open cannot be deleted. */
    @AfterEach
    void removeFolder() throws IOException {
        try (var files = Files.walk(folder.getParent())) {
            files.sorted(java.util.Comparator.reverseOrder()).forEach(file -> file.toFile().delete());
        }
    }

    private static void deleteTree(Path root) throws IOException {
        try (var files = Files.walk(root)) {
            files.sorted(java.util.Comparator.reverseOrder()).forEach(file -> file.toFile().delete());
        }
    }

    private static Map<String, String> manifest(String api, String permissions) {
        return Map.of("Arqueo-Plugin-Api", api, "Arqueo-Plugin-Class", "synthetic.Entry",
                "Arqueo-Plugin-Name", "Synthetic", "Arqueo-Plugin-Version", "1.0",
                "Arqueo-Plugin-Permissions", permissions);
    }

    private Path jar(String name, String parserId, String extra, Map<String, String> manifest) {
        return PluginJars.build(folder, name, PluginJars.entrySource(parserId, extra), manifest);
    }

    private void approve(Path jar) throws IOException {
        new ApprovalFile(folder).approve(FileHashes.sha256(jar), jar.getFileName().toString());
    }

    private static Map<String, Set<String>> reserving(String kind, String id) {
        Map<String, Set<String>> reserved = new java.util.HashMap<>(NOTHING_RESERVED);
        reserved.put(kind, Set.of(id));
        return reserved;
    }

    private PluginLoadResult load(PluginHostAdapter host) {
        return host.load(NOTHING_RESERVED);
    }

    @Test
    void anApprovedPluginContributesItsParser() throws IOException {
        Path plugin = jar("good.jar", "synthetic-format", "", manifest(API_VERSION, ""));
        approve(plugin);

        PluginLoadResult result = load(new PluginHostAdapter(Optional.of(folder)));

        assertThat(result.contributions()).hasSize(1);
        assertThat(((ParserContribution) result.contributions().getFirst()).parser().id()).isEqualTo("synthetic-format");
        assertThat(result.plugins()).singleElement().satisfies(info -> {
            assertThat(info.status()).isEqualTo(PluginStatus.LOADED);
            assertThat(info.name()).isEqualTo("Synthetic");
            assertThat(info.contributions()).containsExactly("parser:synthetic-format");
        });
    }

    @Test
    void aPluginThatIsNotApprovedRunsNothingAndWaitsForApproval() {
        jar("waiting.jar", "synthetic-format", "if (true) throw new IllegalStateException(\"must not run\");",
                manifest(API_VERSION, "READ_MOVEMENTS"));

        PluginLoadResult result = load(new PluginHostAdapter(Optional.of(folder)));

        assertThat(result.contributions()).isEmpty();
        assertThat(result.plugins()).singleElement().satisfies(info -> {
            assertThat(info.status()).isEqualTo(PluginStatus.PENDING_APPROVAL);
            assertThat(info.permissions()).containsExactly("READ_MOVEMENTS");
        });
    }

    @Test
    void approvalIsBoundToTheBytesSoAChangedJarIsPendingAgain() throws IOException {
        Path plugin = jar("changing.jar", "synthetic-format", "", manifest(API_VERSION, ""));
        approve(plugin);
        deleteTree(plugin);
        jar("changing.jar", "synthetic-format", "int changed = 1;", manifest(API_VERSION, ""));

        PluginLoadResult result = load(new PluginHostAdapter(Optional.of(folder)));

        assertThat(result.contributions()).isEmpty();
        assertThat(result.plugins()).singleElement().extracting(PluginInfo::status)
                .isEqualTo(PluginStatus.PENDING_APPROVAL);
    }

    @Test
    void aPluginBuiltForAnotherContractVersionIsIncompatible() throws IOException {
        // Version 1 had ParserContribution in another package: a plugin built for it cannot load here.
        approve(jar("old.jar", "synthetic-format", "", manifest("1", "")));

        PluginLoadResult result = load(new PluginHostAdapter(Optional.of(folder)));

        assertThat(result.contributions()).isEmpty();
        assertThat(result.plugins()).singleElement().extracting(PluginInfo::status)
                .isEqualTo(PluginStatus.INCOMPATIBLE_API);
    }

    @Test
    void aPluginBuiltForContractThreeStillLoads() throws IOException {
        approve(jar("three.jar", "three-format", "", manifest("3", "")));

        PluginLoadResult result = load(new PluginHostAdapter(Optional.of(folder)));

        assertThat(result.plugins()).singleElement().extracting(PluginInfo::status)
                .isEqualTo(PluginStatus.LOADED);
    }

    @Test
    void anIdAlreadyUsedByTheApplicationRejectsTheWholePlugin() throws IOException {
        approve(jar("clash.jar", "built-in-format", "", manifest(API_VERSION, "")));

        PluginLoadResult result = new PluginHostAdapter(Optional.of(folder))
                .load(reserving(KIND_PARSER, "built-in-format"));

        assertThat(result.contributions()).isEmpty();
        assertThat(result.plugins()).singleElement().extracting(PluginInfo::status).isEqualTo(PluginStatus.CONFLICT);
    }

    @Test
    void aPluginThatFailsWhileRegisteringIsIsolatedFromTheOthers() throws IOException {
        approve(jar("a-broken.jar", "broken-format", "if (true) throw new IllegalStateException(\"boom\");", manifest(API_VERSION, "")));
        approve(jar("b-good.jar", "good-format", "", manifest(API_VERSION, "")));

        PluginLoadResult result = load(new PluginHostAdapter(Optional.of(folder)));

        assertThat(result.plugins()).extracting(PluginInfo::status)
                .containsExactly(PluginStatus.FAILED, PluginStatus.LOADED);
        assertThat(result.contributions()).hasSize(1);
    }

    @Test
    void aPortIsOnlyHandedToAPluginThatDeclaredItsPermission() throws IOException {
        String ask = "java.util.List<Integer> years = context.port("
                + "io.github.gerarc.arqueo.pluginapi.domain.account.api.ListAccountYearsServicePort.class).years();";
        approve(jar("a-denied.jar", "denied-format", ask, manifest(API_VERSION, "")));
        approve(jar("b-allowed.jar", "allowed-format", ask, manifest(API_VERSION, "READ_ACCOUNTS")));
        PluginHostAdapter host = new PluginHostAdapter(Optional.of(folder));
        ListAccountYearsServicePort port = () -> List.of(2031);
        host.offer(port);

        PluginLoadResult result = load(host);

        assertThat(result.plugins()).extracting(PluginInfo::status)
                .containsExactly(PluginStatus.FAILED, PluginStatus.LOADED);
    }

    @Test
    void aPluginStopsAndStartsAgainWithoutARestart() throws IOException {
        Path plugin = jar("live.jar", "live-format", "", manifest(API_VERSION, ""));
        approve(plugin);
        String sha256 = FileHashes.sha256(plugin);
        PluginHostAdapter host = new PluginHostAdapter(Optional.of(folder));
        List<String> changes = new java.util.ArrayList<>();
        host.addListener(() -> changes.add("changed"));
        load(host);

        host.deactivate(sha256);
        assertThat(host.contributions()).isEmpty();
        assertThat(host.plugins()).extracting(PluginInfo::status).containsExactly(PluginStatus.PENDING_APPROVAL);

        host.activate(sha256);
        assertThat(host.contributions()).hasSize(1);
        assertThat(host.plugins()).extracting(PluginInfo::status).containsExactly(PluginStatus.LOADED);
        assertThat(changes).hasSize(3);
    }

    @Test
    void lookingAgainFindsANewJarAndForgetsOneThatWentAway() throws IOException {
        Path gone = jar("a-gone.jar", "gone-format", "", manifest(API_VERSION, ""));
        PluginHostAdapter host = new PluginHostAdapter(Optional.of(folder));
        load(host);
        assertThat(host.plugins()).extracting(PluginInfo::fileName).containsExactly("a-gone");

        deleteTree(gone);
        approve(jar("b-new.jar", "new-format", "", manifest(API_VERSION, "")));
        host.rescan();

        assertThat(host.plugins()).singleElement().satisfies(info -> {
            assertThat(info.fileName()).isEqualTo("b-new");
            assertThat(info.status()).isEqualTo(PluginStatus.LOADED);
        });
        assertThat(host.contributions()).hasSize(1);
    }

    @Test
    void aPortAPluginKeptRefusesEveryCallOnceThePluginStops() {
        ListAccountYearsServicePort port = () -> List.of(2031);
        PluginRuntimeContext context = new PluginRuntimeContext(Set.of(PluginPermission.READ_ACCOUNTS),
                Map.of(ListAccountYearsServicePort.class, new PortGrant(PluginPermission.READ_ACCOUNTS, port)),
                new PluginSettingsFile(folder.resolve("settings.properties")));
        ListAccountYearsServicePort kept = context.port(ListAccountYearsServicePort.class);
        PluginSettings keptSettings = context.settings();
        assertThat(kept.years()).containsExactly(2031);

        context.revoke();

        assertThatThrownBy(kept::years).isInstanceOf(PluginPermissionException.class);
        assertThatThrownBy(() -> keptSettings.get("key")).isInstanceOf(PluginPermissionException.class);
        assertThatThrownBy(() -> context.port(ListAccountYearsServicePort.class))
                .isInstanceOf(PluginPermissionException.class);
    }

    @Test
    void aScopedPortIsHandedOnlyToAPluginThatDeclaredAScopeOfItAndGetsItsOwnInstance() {
        ListAccountYearsServicePort scopedPort = () -> List.of(2032);
        var grants = Map.<Class<?>, io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model.ScopedPortGrant>of(
                ListAccountYearsServicePort.class,
                new io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model.ScopedPortGrant(
                        "data:", (id, scopes) -> (ListAccountYearsServicePort) () -> List.of(scopes.size())));
        PluginSettingsFile settings = new PluginSettingsFile(folder.resolve("scoped.properties"));
        PluginRuntimeContext without = new PluginRuntimeContext(Set.of(), "plugin-a", Set.of(), Map.of(), grants, settings);
        PluginRuntimeContext with = new PluginRuntimeContext(Set.of(), "plugin-a", Set.of("data:movement:read", "data:category:read"),
                Map.of(), grants, settings);

        assertThatThrownBy(() -> without.port(ListAccountYearsServicePort.class))
                .isInstanceOf(PluginPermissionException.class);
        assertThat(with.port(ListAccountYearsServicePort.class).years()).containsExactly(2);
        assertThat(scopedPort.years()).containsExactly(2032);
    }

    @Test
    void aManifestWithAnUnknownFieldFailsToLoadSoATypoIsNeverIgnored() throws IOException {
        Path plugin = jar("typo.jar", "synthetic-format", "", manifest(API_VERSION, ""));
        Path manifestFile = plugin.resolve("plugin.json");
        String text = Files.readString(manifestFile);
        Files.writeString(manifestFile, text.substring(0, text.lastIndexOf('}')) + ",\"scoppes\":[\"data:movement:read\"]}");
        approve(plugin);

        PluginLoadResult result = load(new PluginHostAdapter(Optional.of(folder)));

        assertThat(result.plugins()).singleElement().extracting(PluginInfo::status).isEqualTo(PluginStatus.FAILED);
        assertThat(result.contributions()).isEmpty();
    }

    @Test
    void aManifestWithADataScopeOfAnUnknownShapeIsIncompatible() throws IOException {
        Path plugin = PluginJars.build(folder, "scopes.jar", PluginJars.entrySource("synthetic-format", ""),
                java.util.stream.Stream.concat(manifest(API_VERSION, "").entrySet().stream(),
                        Map.of("Arqueo-Plugin-Scopes", "data:movement:delete").entrySet().stream())
                        .collect(java.util.stream.Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)));
        approve(plugin);
        PluginHostAdapter host = new PluginHostAdapter(Optional.of(folder));

        load(host);

        assertThat(host.plugins()).singleElement().satisfies(info ->
                assertThat(info.status()).isEqualTo(PluginStatus.INCOMPATIBLE_API));
    }

    @Test
    void eventsAreDeliveredOnThePluginsOwnThreadAndAPluginThatKeepsFailingIsCutOff() throws Exception {
        var context = new PluginRuntimeContext(Set.of(), "plugin-a", Set.of(), Map.of(), Map.of(),
                new PluginSettingsFile(folder.resolve("events.properties")));
        var release = new java.util.concurrent.CountDownLatch(1);
        var told = new java.util.concurrent.CountDownLatch(4);
        context.contribute(new io.github.gerarc.arqueo.pluginapi.domain.event.model.EventSubscription<>("plugin-a.listener",
                io.github.gerarc.arqueo.pluginapi.domain.importing.model.ImportFinished.class, event -> {
                    told.countDown();
                    try {
                        release.await();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    throw new IllegalStateException("fails every time");
                }));
        var subscription = (io.github.gerarc.arqueo.pluginapi.domain.event.model.EventSubscription<?>) context.close().get(0);
        var event = new io.github.gerarc.arqueo.pluginapi.domain.importing.model.ImportFinished(1, 0, 0, 0);

        subscription.deliver(event); // returns at once although the listener is blocked
        assertThat(told.await(500, java.util.concurrent.TimeUnit.MILLISECONDS)).isFalse(); // only one of the four calls so far
        release.countDown();
        subscription.deliver(event);
        subscription.deliver(event);
        long deadline = System.currentTimeMillis() + 3000;
        while (System.currentTimeMillis() < deadline) {
            try {
                context.settings();
            } catch (PluginPermissionException cutOff) {
                return;
            }
            Thread.sleep(20);
        }
        throw new AssertionError("The plugin was not cut off after three failures in a row");
    }

    @Test
    void aPluginCutOffForFailingIsReportedWithTheReasonAndStaysApproved() throws Exception {
        var services = new io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.PluginServices();
        var causes = new java.util.concurrent.CopyOnWriteArrayList<String>();
        services.onCutOff((id, reason) -> causes.add(id + ":" + reason));
        var context = new PluginRuntimeContext(Set.of(), "plugin-b", Set.of(), Map.of(), Map.of(),
                new PluginSettingsFile(folder.resolve("cut.properties")),
                io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model.Dependencies.NONE,
                services, folder);
        context.contribute(new io.github.gerarc.arqueo.pluginapi.domain.event.model.EventSubscription<>("plugin-b.listener",
                io.github.gerarc.arqueo.pluginapi.domain.importing.model.ImportFinished.class, event -> {
                    throw new IllegalStateException("fails every time");
                }));
        var subscription = (io.github.gerarc.arqueo.pluginapi.domain.event.model.EventSubscription<?>) context.close().get(0);
        var event = new io.github.gerarc.arqueo.pluginapi.domain.importing.model.ImportFinished(1, 0, 0, 0);

        subscription.deliver(event);
        subscription.deliver(event);
        subscription.deliver(event);
        long deadline = System.currentTimeMillis() + 3000;
        while (causes.isEmpty() && System.currentTimeMillis() < deadline) {
            Thread.sleep(20);
        }

        assertThat(causes).containsExactly("plugin-b:plugin.cutOffFailures");
    }

    @Test
    void aSettingsSectionIsBoundToTheStoreOfItsPluginAndAStatusItemWithoutQueryNeedsNoData() {
        var settings = new PluginSettingsFile(folder.resolve("section.properties"));
        var context = new PluginRuntimeContext(Set.of(), "plugin-c", Set.of(), Map.of(), Map.of(), settings);
        context.contribute(new io.github.gerarc.arqueo.pluginapi.domain.settings.model.SettingsContribution("c.settings",
                "Section", java.util.List.of(new io.github.gerarc.arqueo.pluginapi.domain.settings.model.SettingField(
                        "limit", "Limit", io.github.gerarc.arqueo.pluginapi.domain.settings.model.SettingType.NUMBER, "5",
                        java.util.List.of()))));
        context.contribute(io.github.gerarc.arqueo.pluginapi.domain.status.model.StatusItemContribution.of("c.status",
                "Ready", io.github.gerarc.arqueo.pluginapi.domain.status.model.StatusTone.GOOD));

        var bound = context.close();

        var section = (io.github.gerarc.arqueo.pluginapi.domain.settings.model.BoundSettings) bound.get(0);
        section.write().accept("limit", "9");
        assertThat(settings.get("limit")).contains("9");
        assertThat(section.pluginId()).isEqualTo("plugin-c");
        assertThat(((io.github.gerarc.arqueo.pluginapi.domain.status.model.BoundStatusItem) bound.get(1)).data()).isNull();
    }

    @Test
    void anObjectThatServesNoPortOfTheContractIsRefused() {
        PluginHostAdapter host = new PluginHostAdapter(Optional.of(folder));
        Supplier<String> notAPort = () -> "data";

        assertThatThrownBy(() -> host.offer(notAPort)).isInstanceOf(IllegalArgumentException.class);
    }

    /** A plugin that contributes only {@code contribution} (Java source of an expression). */
    private static String contributing(String contribution) {
        return "package synthetic;\n"
                + "import io.github.gerarc.arqueo.pluginapi.domain.plugin.api.PluginContext;\n"
                + "import io.github.gerarc.arqueo.pluginapi.domain.plugin.spi.ArqueoPlugin;\n"
                + "import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;\n"
                + "import io.github.gerarc.arqueo.pluginapi.domain.event.model.EventSubscription;\n"
                + "import io.github.gerarc.arqueo.pluginapi.domain.importing.model.ImportFinished;\n"
                + "public class Entry implements ArqueoPlugin {\n"
                + "  public void register(PluginContext context) {\n"
                + "    context.contribute(" + contribution + ");\n"
                + "  }\n"
                + "}\n";
    }

    @Test
    void aWidgetIsBoundToTheDataPortOfItsPluginAndNeedsADataScope() throws IOException {
        String widget = "new io.github.gerarc.arqueo.pluginapi.domain.widget.model.WidgetContribution(\"w\", \"W\","
                + " io.github.gerarc.arqueo.pluginapi.domain.widget.model.WidgetSize.SMALL,"
                + " new io.github.gerarc.arqueo.pluginapi.domain.widget.model.KpiSpec("
                + " io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery.all(\"movement\"), \"n\", \"N\","
                + " io.github.gerarc.arqueo.pluginapi.domain.widget.model.ValueFormat.NUMBER))";
        approve(PluginJars.build(folder, "a-without.jar", contributing(widget), manifest(API_VERSION, "")));
        Map<String, String> scoped = new java.util.HashMap<>(manifest(API_VERSION, ""));
        scoped.put("Arqueo-Plugin-Scopes", "data:movement:read");
        approve(PluginJars.build(folder, "b-with.jar", contributing(widget), scoped));
        PluginHostAdapter host = new PluginHostAdapter(Optional.of(folder));
        host.offerScoped(io.github.gerarc.arqueo.pluginapi.domain.data.api.QueryDataServicePort.class, "data:",
                (id, scopes) -> new io.github.gerarc.arqueo.pluginapi.domain.data.api.QueryDataServicePort() {
                    public List<io.github.gerarc.arqueo.pluginapi.domain.data.model.EntityInfo> entities() {
                        return List.of();
                    }

                    public io.github.gerarc.arqueo.pluginapi.domain.data.model.DataRows query(
                            io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery query) {
                        return new io.github.gerarc.arqueo.pluginapi.domain.data.model.DataRows(List.of(), false);
                    }
                });

        PluginLoadResult result = load(host);

        assertThat(result.plugins()).extracting(PluginInfo::status)
                .containsExactly(PluginStatus.FAILED, PluginStatus.LOADED);
        assertThat(result.contributions()).singleElement().isInstanceOf(
                io.github.gerarc.arqueo.pluginapi.domain.widget.model.BoundWidget.class);
    }

    private static String queryingWidget() {
        return "package synthetic;\n"
                + "import io.github.gerarc.arqueo.pluginapi.domain.plugin.api.PluginContext;\n"
                + "import io.github.gerarc.arqueo.pluginapi.domain.plugin.spi.ArqueoPlugin;\n"
                + "import io.github.gerarc.arqueo.pluginapi.domain.data.api.QueryDataServicePort;\n"
                + "import io.github.gerarc.arqueo.pluginapi.domain.data.model.*;\n"
                + "import io.github.gerarc.arqueo.pluginapi.domain.widget.model.*;\n"
                + "public class Entry implements ArqueoPlugin {\n"
                + "  public void register(PluginContext context) {\n"
                + "    DataRows rows = context.port(QueryDataServicePort.class).query(new DataQuery(\"movement\","
                + " java.util.Optional.of(new CompareFilter(\"amount\", Operator.GT, new java.math.BigDecimal(\"1.50\"))),"
                + " java.util.List.of(), java.util.List.of(), java.util.List.of(), java.util.List.of(), 0, 0));\n"
                + "    Object amount = rows.rows().get(0).get(\"amount\");\n"
                + "    context.contribute(new WidgetContribution(\"w\", \"rows-\" + rows.rows().size() + \"-\" + amount + \"-\""
                + " + rows.rows().get(0).get(\"date\"), WidgetSize.SMALL, new KpiSpec(DataQuery.all(\"movement\"), \"n\","
                + " \"N\", ValueFormat.NUMBER)));\n"
                + "  }\n"
                + "}\n";
    }

    private PluginHostAdapter hostServingTwoRows() {
        PluginHostAdapter host = new PluginHostAdapter(Optional.of(folder));
        host.offerScoped(io.github.gerarc.arqueo.pluginapi.domain.data.api.QueryDataServicePort.class, "data:",
                (id, scopes) -> new io.github.gerarc.arqueo.pluginapi.domain.data.api.QueryDataServicePort() {
                    public List<io.github.gerarc.arqueo.pluginapi.domain.data.model.EntityInfo> entities() {
                        return List.of();
                    }

                    public io.github.gerarc.arqueo.pluginapi.domain.data.model.DataRows query(
                            io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery query) {
                        // The filter crossed the process boundary as data and arrives intact.
                        assertThat(query.filter().orElseThrow()).isEqualTo(
                                new io.github.gerarc.arqueo.pluginapi.domain.data.model.CompareFilter("amount",
                                        io.github.gerarc.arqueo.pluginapi.domain.data.model.Operator.GT,
                                        new java.math.BigDecimal("1.50")));
                        return new io.github.gerarc.arqueo.pluginapi.domain.data.model.DataRows(List.of(
                                Map.of("amount", new java.math.BigDecimal("12.50"), "date", java.time.LocalDate.of(2026, 1, 5)),
                                Map.of("amount", new java.math.BigDecimal("3"), "date", java.time.LocalDate.of(2026, 1, 6))),
                                false);
                    }
                });
        return host;
    }

    @Test
    void anIsolatedPluginRunsInAChildProcessAndItsQueriesAnswerWithTheHostsPort() throws IOException {
        Map<String, String> isolated = new java.util.HashMap<>(manifest(API_VERSION, ""));
        isolated.put("Arqueo-Plugin-Scopes", "data:movement:read");
        isolated.put("Arqueo-Plugin-Isolation", "process");
        approve(PluginJars.build(folder, "isolated.jar", queryingWidget(), isolated));

        PluginLoadResult result = load(hostServingTwoRows());

        assertThat(result.plugins()).extracting(PluginInfo::status).containsExactly(PluginStatus.LOADED);
        var widget = (io.github.gerarc.arqueo.pluginapi.domain.widget.model.BoundWidget) result.contributions().getFirst();
        assertThat(widget.widget().title()).isEqualTo("rows-2-12.50-2026-01-05");
    }

    @Test
    void anIsolatedPluginWithoutTheScopeFailsBecauseTheHostRefusesItsQuery() throws IOException {
        Map<String, String> isolated = new java.util.HashMap<>(manifest(API_VERSION, ""));
        isolated.put("Arqueo-Plugin-Isolation", "process");
        approve(PluginJars.build(folder, "isolated.jar", queryingWidget(), isolated));

        PluginLoadResult result = load(hostServingTwoRows());

        assertThat(result.plugins()).extracting(PluginInfo::status).containsExactly(PluginStatus.FAILED);
    }

    private static String service(String registerBody, String widgetTitle) {
        return "package synthetic;\n"
                + "import io.github.gerarc.arqueo.pluginapi.domain.plugin.api.PluginContext;\n"
                + "import io.github.gerarc.arqueo.pluginapi.domain.plugin.spi.ArqueoPlugin;\n"
                + "import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery;\n"
                + "import io.github.gerarc.arqueo.pluginapi.domain.widget.model.*;\n"
                + "import java.util.Map;\n"
                + "public class Entry implements ArqueoPlugin {\n"
                + "  public void register(PluginContext context) {\n"
                + "    " + registerBody + "\n"
                + (widgetTitle == null ? "" : "    context.contribute(new WidgetContribution(\"w\", " + widgetTitle
                + ", WidgetSize.SMALL, new KpiSpec(DataQuery.all(\"movement\"), \"n\", \"N\", ValueFormat.NUMBER)));\n")
                + "  }\n"
                + "}\n";
    }

    private Map<String, String> manifestWith(String key, String value) {
        Map<String, String> manifest = new java.util.HashMap<>(manifest(API_VERSION, ""));
        manifest.put(key, value);
        manifest.put("Arqueo-Plugin-Scopes", "data:movement:read");
        return manifest;
    }

    private PluginLoadResult loadWithDataPort(PluginHostAdapter host) {
        host.offerScoped(io.github.gerarc.arqueo.pluginapi.domain.data.api.QueryDataServicePort.class, "data:",
                (id, scopes) -> new io.github.gerarc.arqueo.pluginapi.domain.data.api.QueryDataServicePort() {
                    public List<io.github.gerarc.arqueo.pluginapi.domain.data.model.EntityInfo> entities() {
                        return List.of();
                    }

                    public io.github.gerarc.arqueo.pluginapi.domain.data.model.DataRows query(
                            io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery query) {
                        return new io.github.gerarc.arqueo.pluginapi.domain.data.model.DataRows(List.of(), false);
                    }
                });
        return load(host);
    }

    @Test
    void aPluginCallsAServiceOfAPluginItRequiresAndTheProviderLoadsFirst() throws IOException {
        // "a-consumer" sorts before "z-provider" but needs it, so the provider is loaded first.
        approve(PluginJars.build(folder, "z-provider.jar",
                service("context.provide(\"echo\", request -> Map.of(\"out\", \"got-\" + request.get(\"in\")));", null),
                manifest(API_VERSION, "")));
        approve(PluginJars.build(folder, "a-consumer.jar", service(
                "String out = (String) context.call(\"z-provider\", \"echo\", Map.of(\"in\", \"x\")).get(\"out\");",
                "out"), manifestWith("Arqueo-Plugin-Requires", "z-provider")));

        PluginLoadResult result = loadWithDataPort(new PluginHostAdapter(Optional.of(folder)));

        assertThat(result.plugins()).extracting(PluginInfo::status)
                .containsExactly(PluginStatus.LOADED, PluginStatus.LOADED);
        var widget = (io.github.gerarc.arqueo.pluginapi.domain.widget.model.BoundWidget) result.contributions().getFirst();
        assertThat(widget.widget().title()).isEqualTo("got-x");
    }

    @Test
    void aPluginCannotCallAServiceOfAPluginItDidNotDeclare() throws IOException {
        approve(PluginJars.build(folder, "provider.jar",
                service("context.provide(\"echo\", request -> Map.of());", null), manifest(API_VERSION, "")));
        approve(PluginJars.build(folder, "undeclared.jar",
                service("context.call(\"provider\", \"echo\", Map.of());", "\"x\""),
                manifestWith("Arqueo-Plugin-Api", API_VERSION)));

        PluginLoadResult result = loadWithDataPort(new PluginHostAdapter(Optional.of(folder)));

        assertThat(result.plugins()).extracting(PluginInfo::status)
                .containsExactly(PluginStatus.LOADED, PluginStatus.FAILED);
    }

    @Test
    void aPluginWhoseRequiredPluginIsNotRunningFailsWithTheReasonAndStopsWhenItsProviderIsRevoked() throws IOException {
        Path provider = PluginJars.build(folder, "provider.jar",
                service("context.provide(\"echo\", request -> Map.of());", null), manifest(API_VERSION, ""));
        approve(provider);
        Path needy = PluginJars.build(folder, "needy.jar", service("", "\"x\""),
                manifestWith("Arqueo-Plugin-Requires", "provider,absent"));
        approve(needy);
        PluginHostAdapter host = new PluginHostAdapter(Optional.of(folder));

        PluginLoadResult result = loadWithDataPort(host);

        assertThat(result.plugins()).filteredOn(info -> info.fileName().equals("needy")).singleElement()
                .satisfies(info -> {
                    assertThat(info.status()).isEqualTo(PluginStatus.FAILED);
                    assertThat(info.reason()).contains("plugin.missingDependency");
                });

        Path dependent = PluginJars.build(folder, "dependent.jar", service("", "\"x\""),
                manifestWith("Arqueo-Plugin-Requires", "provider"));
        approve(dependent);
        host.rescan();
        assertThat(host.plugins()).filteredOn(info -> info.fileName().equals("dependent")).singleElement()
                .satisfies(info -> assertThat(info.status()).isEqualTo(PluginStatus.LOADED));

        host.deactivate(FileHashes.sha256(provider));

        assertThat(host.plugins()).filteredOn(info -> info.fileName().equals("dependent")).singleElement()
                .satisfies(info -> assertThat(info.status()).isNotEqualTo(PluginStatus.LOADED));
    }

    @Test
    void aPluginCanShowAtMostFiveNoticesAMinuteAndLongOnesAreCut() throws IOException {
        approve(PluginJars.build(folder, "noisy.jar", service(
                "for (int i = 0; i < 7; i++) { context.notify(\"n\" + i + \"x\".repeat(300), "
                        + "io.github.gerarc.arqueo.pluginapi.domain.plugin.model.NoticeLevel.WARNING); }", "\"w\""),
                manifestWith("Arqueo-Plugin-Api", API_VERSION)));
        PluginHostAdapter host = new PluginHostAdapter(Optional.of(folder));
        List<io.github.gerarc.arqueo.domain.plugin.model.PluginNotice> notices = new java.util.concurrent.CopyOnWriteArrayList<>();
        host.onNotice(notices::add);

        loadWithDataPort(host);

        assertThat(notices).hasSize(5);
        assertThat(notices).allSatisfy(notice -> {
            assertThat(notice.pluginId()).isEqualTo("noisy");
            assertThat(notice.level()).isEqualTo("WARNING");
            assertThat(notice.message()).hasSize(200);
        });
    }

    @Test
    void aPluginReadsItsTextsInTheLanguageOfTheUserAndFallsBackToTheDefaultFile() throws IOException {
        Path plugin = PluginJars.build(folder, "texts.jar", service(
                "String title = context.text(\"greeting\", \"A\") + \"|\" + context.text(\"only.default\") + \"|\" "
                        + "+ context.text(\"missing\");", "title"), manifestWith("Arqueo-Plugin-Api", API_VERSION));
        Path i18n = Files.createDirectories(plugin.resolve("i18n"));
        Files.writeString(i18n.resolve("messages.properties"), "greeting=Hello {0}\nonly.default=Default text\n");
        Files.writeString(i18n.resolve("messages_es.properties"), "greeting=Hola {0}\n");
        approve(plugin);
        java.util.Locale previous = java.util.Locale.getDefault();
        java.util.Locale.setDefault(java.util.Locale.forLanguageTag("es"));
        try {
            PluginLoadResult result = loadWithDataPort(new PluginHostAdapter(Optional.of(folder)));

            var widget = (io.github.gerarc.arqueo.pluginapi.domain.widget.model.BoundWidget) result.contributions().getFirst();
            assertThat(widget.widget().title()).isEqualTo("Hola A|Default text|missing");
        } finally {
            java.util.Locale.setDefault(previous);
        }
    }

    @Test
    void anEventSubscriptionLoadsOnlyWhenThePluginDeclaresThePermissionItsEventNeeds() throws IOException {
        String listener = "new EventSubscription<>(\"synthetic.listener\", ImportFinished.class, event -> { })";
        approve(PluginJars.build(folder, "a-undeclared.jar", contributing(listener), manifest(API_VERSION, "")));
        approve(PluginJars.build(folder, "b-declared.jar", contributing(listener),
                manifest(API_VERSION, "READ_IMPORTS")));

        PluginLoadResult result = load(new PluginHostAdapter(Optional.of(folder)));

        assertThat(result.plugins()).extracting(PluginInfo::status)
                .containsExactly(PluginStatus.FAILED, PluginStatus.LOADED);
        assertThat(result.plugins().getFirst().reason()).contains("plugin.missingPermission");
    }

    @Test
    void aKindOfContributionTheApplicationHasNoPlaceForFailsThePlugin() throws IOException {
        String mystery = "new Contribution() { public String kind() { return \"mystery\"; } "
                + "public String id() { return \"synthetic.mystery\"; } }";
        approve(PluginJars.build(folder, "mystery.jar", contributing(mystery), manifest(API_VERSION, "")));

        PluginLoadResult result = load(new PluginHostAdapter(Optional.of(folder)));

        assertThat(result.plugins()).singleElement().satisfies(info -> {
            assertThat(info.status()).isEqualTo(PluginStatus.FAILED);
            assertThat(info.reason()).contains("plugin.unknownContribution");
        });
    }

    private static String actionSource(String id, String shortcut) {
        return "package synthetic;\n"
                + "import io.github.gerarc.arqueo.pluginapi.domain.plugin.api.PluginContext;\n"
                + "import io.github.gerarc.arqueo.pluginapi.domain.plugin.spi.ArqueoPlugin;\n"
                + "import io.github.gerarc.arqueo.pluginapi.domain.action.model.ActionContribution;\n"
                + "import java.util.Optional;\n"
                + "public class Entry implements ArqueoPlugin {\n"
                + "  public void register(PluginContext context) {\n"
                + "    context.contribute(new ActionContribution(\"" + id + "\", \"Do it\", "
                + "Optional.of(\"" + shortcut + "\"), () -> { }));\n"
                + "  }\n"
                + "}\n";
    }

    @Test
    void anActionContributionLoadsAndAnIdOfTheApplicationIsAConflict() throws IOException {
        approve(PluginJars.build(folder, "action.jar", actionSource("plugin.do", "ctrl+alt+KeyJ"), manifest(API_VERSION, "")));

        PluginLoadResult free = load(new PluginHostAdapter(Optional.of(folder)));
        assertThat(free.plugins()).singleElement().satisfies(info -> {
            assertThat(info.status()).isEqualTo(PluginStatus.LOADED);
            assertThat(info.contributions()).containsExactly("action:plugin.do");
        });

        PluginLoadResult taken = new PluginHostAdapter(Optional.of(folder))
                .load(reserving(KIND_ACTION, "plugin.do"));
        assertThat(taken.plugins()).singleElement().extracting(PluginInfo::status).isEqualTo(PluginStatus.CONFLICT);
    }

    @Test
    void aMalformedShortcutFailsThePlugin() throws IOException {
        approve(PluginJars.build(folder, "bad-shortcut.jar", actionSource("plugin.bad", "K"), manifest(API_VERSION, "")));

        assertThat(load(new PluginHostAdapter(Optional.of(folder))).plugins()).singleElement()
                .extracting(PluginInfo::status).isEqualTo(PluginStatus.FAILED);
    }

    private static String load(String className) {
        return "try { Class.forName(\"" + className + "\"); } catch (ClassNotFoundException e) { throw new IllegalStateException(e); }";
    }

    @Test
    void aPluginCannotReachTheDomainOnlyTheContract() throws IOException {
        String reachDomain = load("io.github.gerarc.arqueo.domain.shared.model.Money");
        String reachContract = load("io.github.gerarc.arqueo.pluginapi.domain.parser.model.Position");
        approve(jar("a-domain.jar", "domain-format", reachDomain, manifest(API_VERSION, "")));
        approve(jar("b-contract.jar", "contract-format", reachContract, manifest(API_VERSION, "")));

        PluginLoadResult result = load(new PluginHostAdapter(Optional.of(folder)));

        assertThat(result.plugins()).extracting(PluginInfo::status)
                .containsExactly(PluginStatus.FAILED, PluginStatus.LOADED);
    }

    @Test
    void aPluginCanReachTheWholeContractIncludingTheViewExtension() throws IOException {
        approve(jar("a-view.jar", "view-format",
                load("io.github.gerarc.arqueo.pluginapi.infrastructure.entrypoints.javafx.view.model.ViewContribution"),
                manifest(API_VERSION, "")));
        approve(jar("b-javafx.jar", "javafx-format", load("javafx.scene.Node"), manifest(API_VERSION, "")));

        PluginLoadResult result = load(new PluginHostAdapter(Optional.of(folder)));

        assertThat(result.plugins()).extracting(PluginInfo::status)
                .containsExactly(PluginStatus.LOADED, PluginStatus.LOADED);
    }

    @Test
    void aGarbledApprovalFileApprovesNothing() throws IOException {
        Files.writeString(folder.getParent().resolve("approved-plugins.txt"), "not a hash\n\u0000\u0001 garbage\n");

        assertThat(new ApprovalFile(folder).read()).isEmpty();
    }

    @Test
    void withoutAFolderThereAreNoPlugins() {
        PluginHostAdapter host = new PluginHostAdapter(Optional.empty());

        assertThat(load(host).plugins()).isEmpty();
        assertThat(host.plugins()).isEqualTo(List.of());
    }

    @Test
    void aFileSwappedAfterItWasHashedNeverRuns() throws IOException {
        Path plugin = jar("swap.jar", "synthetic-format", "", manifest(API_VERSION, ""));
        String approvedHash = FileHashes.sha256(plugin);
        PluginHostAdapter host = new PluginHostAdapter(Optional.of(folder));
        load(host);
        jar("swap.jar", "another-format", "", manifest(API_VERSION, ""));
        new ApprovalFile(folder).approve(approvedHash, "swap.jar");

        host.activate(approvedHash);

        assertThat(host.plugins()).singleElement().satisfies(info ->
                assertThat(info.status()).isNotEqualTo(PluginStatus.LOADED));
        assertThat(host.contributions()).isEmpty();
    }
}
