# API reference

Everything a plugin may use is in the package `io.github.gerarc.arqueo.pluginapi.domain` (modules `libs/plugin-api` and,
for screens,
`libs/plugin-api-ui`). **The contract depends on nothing but the Java platform**: no domain type of Arqueo appears in
it, so a plugin compiles against these two small modules alone. The contract version is `4`
(`PluginApiConstants.API_VERSION`). Version `4` only adds to `3` (cards and funds in parsers and importers), so Arqueo
loads plugins built for either; set `api` in `plugin.json` to `4` to use what is new. Plugins built for `2` or older
must be rebuilt.

## How the contract is organised

The contract follows the same layout as Arqueo itself: **feature first, then role**. Everything lives under
`pluginapi.domain`:
it is the *domain* of the plugin port (its model and its ports), and the adapters that connect it to Arqueo live outside
it, in the plugin host.

```text
io.github.gerarc.arqueo.pluginapi.domain.<feature>.api         what a plugin CALLS            (interfaces named <Verb><Noun>ServicePort)
io.github.gerarc.arqueo.pluginapi.domain.<feature>.spi         what a plugin IMPLEMENTS       (StatementParser, ArqueoPlugin)
io.github.gerarc.arqueo.pluginapi.domain.<feature>.model       data both sides exchange       (records and enums, contributions too)
io.github.gerarc.arqueo.pluginapi.domain.<feature>.exception   what can go wrong
```

| Feature                                                  | `api` (you call)                                                | `spi` (you implement) | `model`                                                                                                                                      |
|----------------------------------------------------------|-----------------------------------------------------------------|-----------------------|----------------------------------------------------------------------------------------------------------------------------------------------|
| `plugin`                                                 | `PluginContext`, `PluginSettings`                               | `ArqueoPlugin`        | `Contribution`, `Platform`, `PluginPermission`, `RequiresPermission`                                                                         |
| `parser`                                                 |                                                                 | `StatementParser`     | `ParserContribution`, `DocumentText`, `PageText`, `LineText`, `WordText`, `ParsedStatement`, `ParsedTransaction`, `MovementKind`, `Position`, `ParserFormat`, `ProductKind`, `ParsedFigure`, `FigureKind`, `ParsedTerm`, `TermType`, `ParsedUnits`, `ParsedPercent`, `ParsedLineDetail` |
| `movement`                                               | `ReadMovementsServicePort`                                      |                       | `MovementRequest`, `MovementPage`, `MovementInfo`                                                                                            |
| `account`                                                | `ListAccountYearsServicePort`, `ReadAccountCoverageServicePort` |                       | `AccountCoverageInfo`, `PeriodInfo`                                                                                                          |
| `report`                                                 | `ReadSummaryServicePort`                                        |                       | `SummaryInfo`, `MonthInfo`                                                                                                                   |
| `theme`                                                  |                                                                 |                       | `ThemeContribution`                                                                                                                          |
| `event`                                                  |                                                                 | `EventListener`       | `ArqueoEvent`, `EventSubscription`                                                                                                           |
| `importing`                                              |                                                                 |                       | `ImportFinished`                                                                                                                             |
| `action`                                                 |                                                                 |                       | `ActionContribution`                                                                                                                         |
| `infrastructure.entrypoints.javafx.view` (plugin-api-ui) |                                                                 |                       | `ViewContribution`                                                                                                                           |

JavaFX is infrastructure, so a type that needs it cannot be part of the `domain` of the contract. The screens live in
a separate module, `plugin-api-ui`, under `pluginapi.infrastructure.entrypoints.javafx`: the extension point of the
JavaFX frontend. It depends on `domain` and never the other way round, and a frontend that is not JavaFX simply does
not offer it.

Arqueo has its own, richer model inside. It translates between the two at its edge, so what you see never changes
when Arqueo's internals do. See [the architecture of the contract](README.md#the-architecture-of-the-contract).

## `ArqueoPlugin`

```java
public interface ArqueoPlugin {
    void register(PluginContext context);

    default void unregister() {
    }
}
```

The entry point. The manifest names the implementing class; it needs a public constructor without parameters.
Arqueo creates it and calls `register` exactly once. When the user revokes the plugin, or its file goes away, Arqueo
calls `unregister` once and stops using what the plugin contributed; release there what you hold outside your
contributions (threads, open files). A plugin that only contributes does not need to override it. Starting the plugin
again creates a new instance.

## `PluginContext`

```java
public interface PluginContext {
    void contribute(Contribution contribution);

    Set<PluginPermission> granted();

    <T> T port(Class<T> type);

    PluginSettings settings();
}
```

| Method       | Meaning                                                                                                                                  |
|--------------|------------------------------------------------------------------------------------------------------------------------------------------|
| `contribute` | Adds something to the application. Valid only while `register` runs.                                                                     |
| `granted`    | The permissions you declared and the user approved.                                                                                      |
| `port`       | A read-only port of the application. Throws `PluginPermissionException` when the port is not offered or its permission was not declared. |
| `settings`   | The plugin's own settings, kept between runs (see [Settings](#pluginsettings)). Needs no permission.                                     |

### Ports

A port is handed out only for a permission you declared. Each port names that permission itself with
`@RequiresPermission`, so its Javadoc tells you what to put in the manifest. They are read-only, they return the same
data the screens of Arqueo show, and everything they return is a plain record of the contract (`BigDecimal` amounts,
ISO currency codes, `LocalDate`):

| Permission       | Port (`io.github.gerarc.arqueo.pluginapi.domain...api`) | What it gives                                        |
|------------------|---------------------------------------------------------|------------------------------------------------------|
| `READ_MOVEMENTS` | `movement.ReadMovementsServicePort`                     | Transactions of a date range, optionally by text.    |
| `READ_ACCOUNTS`  | `account.ListAccountYearsServicePort`                   | The years with data.                                 |
| `READ_ACCOUNTS`  | `account.ReadAccountCoverageServicePort`                | Per account and year: covered periods and gaps.      |
| `READ_REPORTS`   | `report.ReadSummaryServicePort`                         | Income, expense and net of a period, month by month. |

Ask for ports **while `register` runs** and keep the reference; once the plugin is stopped, every call through it
throws `PluginPermissionException`. Calls may take a moment, so make them off the UI
thread in a view (see [Views](views.md)). More ports will be added over time, always read-only and always behind a
permission.

### `PluginSettings`

```java
public interface PluginSettings {
    Optional<String> get(String key);

    void put(String key, String value);   // written to disk before it returns

    void remove(String key);

    Map<String, String> all();
}
```

A small text store that belongs to your plugin, for its own preferences. Arqueo keeps it on the user's computer,
outside its database, in a file bound to your entry class: it survives restarts and new versions of your JAR, and no
other plugin reads it through the contract. Keys are 1 to 100 letters, digits, `.`, `_` or `-`; a value is at most
10 000 characters; a plugin keeps at most 200 entries (`PluginApiConstants.SETTINGS_*`). Breaking a limit throws
`IllegalArgumentException`. Once the plugin is stopped every call throws `PluginPermissionException`. Do not keep
personal data in it.

## Events

A plugin subscribes to one type of event with an `EventSubscription`; a plugin can contribute several. Every event is
a record of the contract in its feature's `model` package that implements `ArqueoEvent` and names, with
`@RequiresPermission`, the permission you must declare to subscribe to it. Events carry facts only: never file names,
paths or statement content.

```java
context.contribute(new EventSubscription<>("myplugin.imports", ImportFinished.class, event -> refreshMyCache()));
```

| Event (`io.github.gerarc.arqueo.pluginapi.domain...model`)                 | Permission     | When                                                               |
|----------------------------------------------------------------------------|----------------|--------------------------------------------------------------------|
| `importing.ImportFinished(imported, alreadyImported, failed, unsupported)` | `READ_IMPORTS` | An import of statements ended and its data is stored. Counts only. |
| `importing.StatementImported(institution, from, to, newMovements)` | `READ_IMPORTS` | One file was imported. |
| `importing.StatementRejected(code)` | `READ_IMPORTS` | One file was not imported; the code says why, never text of the file. |
| `data.EntityChanged(entity, entityId, operation, actor)` | `READ_CHANGES` | A row of an editable entity changed (not told to the plugin that made the change). |
| `data.ClassificationRulesApplied(matched, written, cleared)` | `READ_CHANGES` | The classification rules ran and changed something. |
| `event.AppLifecycle(closing)` | `READ_LIFECYCLE` | Arqueo started, or is about to close (best effort: a closing plugin may be stopped before it runs). |
| `event.ViewOpened(viewId)` | `READ_LIFECYCLE` | The user opened a view: a built-in name (`accounts`, `summary`, ...) or the id of a plugin view. Only the id. |
| `planning.BudgetExceeded(budgetId, categoryId, month, currency, spent, cap)` | `READ_REPORTS` | A monthly budget crossed its cap after an import, a rule run or a change of a movement. Told once per crossing, not again while it stays over; what was over when Arqueo started is not told. |

**Chains.** A change a plugin makes while reacting to an event causes new events (for example `EntityChanged`). Such a
chain is cut at depth 3: the application's own event is depth 0, what a plugin's reaction causes is 1, what that causes
is 2, and a third step is not delivered (it is logged). So two plugins that answer each other cannot loop for ever.

The listener runs on the thread where the event happened, never on the JavaFX thread: return quickly. One that throws
is logged and never affects Arqueo or the other listeners. A subscription whose permission you did not declare, or to
a type that is not an event of the contract, makes the plugin fail to load. More events will be added over time, the
same way.

## `Contribution`

```java
public interface Contribution {
    String kind();                  // "parser", "theme", "action", "view", "event"

    String id();                    // unique among contributions of the same kind

    default Set<Platform> platforms() {
        return Set.of(Platform.DESKTOP, Platform.WEB);
    }
}
```

Each kind has one handler in Arqueo that takes it to the system that owns it. A kind Arqueo has no handler for makes
the plugin fail to load. The desktop skips a contribution whose `platforms()` does not include `DESKTOP`. A
contribution type can name a permission with `@RequiresPermission`, like a port: a plugin that contributes it without
declaring that permission fails to load. Ids are unique **per kind**: ids the application itself uses are reserved, and two plugins cannot share one.

## Contributions

| Type                                                                                                                | Kind     | Platforms    | Page                                |
|---------------------------------------------------------------------------------------------------------------------|----------|--------------|-------------------------------------|
| `ParserContribution(StatementParser parser)`                                                                        | `parser` | desktop, web | [Parsers](parsers.md)               |
| `ThemeContribution(String id, String label, boolean dark, Map<String,String> colours, Optional<String> desktopCss)` | `theme`  | desktop, web | [Themes](themes.md)                 |
| `ActionContribution(String id, String title, Optional<String> defaultShortcut, Runnable handler)`                   | `action` | desktop      | [Actions](actions-and-shortcuts.md) |
| `ViewContribution(String id, String title, Supplier<Node> factory)` (module `plugin-api-ui`)                        | `view`   | desktop      | [Views](views.md)                   |
| `EventSubscription(String id, Class<E> type, EventListener<E> listener)`, needs the permission of the event         | `event`  | desktop, web | [Events](#events)                   |

## `PluginPermission`

A declaration of what the plugin needs. It is what the user reads before approving.

| Permission       | Meaning                                                                  |
|------------------|--------------------------------------------------------------------------|
| `READ_MOVEMENTS` | Read transactions.                                                       |
| `READ_ACCOUNTS`  | Read accounts and the periods their statements cover.                    |
| `READ_REPORTS`   | Read computed reports (the summary).                                     |
| `READ_IMPORTS`   | Be told when an import ends, with its counts (no file names or content). |
| `READ_LIFECYCLE` | Be told when Arqueo starts and is about to close. |

## `Platform`

`DESKTOP` and `WEB`. A frontend runs only the contributions that list it.

## Manifest attributes

See [Getting started](getting-started.md#the-manifest). The constants are in `PluginApiConstants`.

## Errors and statuses

| You did                                                        | Result                                        |
|----------------------------------------------------------------|-----------------------------------------------|
| Built for another contract version                             | Incompatible                                  |
| Declared an unknown permission                                 | Incompatible (it cannot be approved)          |
| Entry class not found, or `register` threw                     | Failed                                        |
| Contributed nothing                                            | Failed                                        |
| Contributed a kind Arqueo has no place for                     | Failed                                        |
| Contributed something whose permission you did not declare     | Failed                                        |
| Used a malformed shortcut text, or a malformed colour          | Failed                                        |
| Referred to a class of Arqueo that is not part of the contract | Failed (the class is not visible to a plugin) |
| Used an id already taken for that kind                         | Conflict (nothing of the plugin is applied)   |

`Error`s such as a linkage error while loading your classes are caught too: a plugin cannot take Arqueo down.

## Compatibility

A plugin sees **only** the Java platform, JavaFX and this contract: Arqueo loads each plugin with a class loader that
hides everything else. That makes the promise simple and checkable. Within one contract version the types of the
contract stay source- and binary-compatible, whatever happens inside Arqueo. A change that cannot be compatible raises
the contract version, and plugins built for the old one are listed as *Incompatible* instead of failing in strange ways.

## Next

[Cookbook](cookbook.md) · [Troubleshooting](troubleshooting.md) · [Publishing](publishing.md)
