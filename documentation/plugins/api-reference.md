# API reference

Everything a plugin may use is in the package `io.github.gerarc.arqueo.pluginapi` (module `libs/plugin-api`) and
the domain types some contributions mention. The contract version is `1` (`PluginApiConstants.API_VERSION`). It
goes up whenever a change could break a plugin built for the previous one.

## `ArqueoPlugin`

```java
public interface ArqueoPlugin {
    void register(PluginContext context);
}
```

The entry point. The manifest names the implementing class; it needs a public constructor without parameters.
Arqueo creates it and calls `register` exactly once.

## `PluginContext`

```java
public interface PluginContext {
    void contribute(Contribution contribution);

    Set<PluginPermission> granted();

    <T> T port(Class<T> type);
}
```

| Method       | Meaning                                                                                                                                  |
|--------------|------------------------------------------------------------------------------------------------------------------------------------------|
| `contribute` | Adds something to the application. Valid only while `register` runs.                                                                     |
| `granted`    | The permissions you declared and the user approved.                                                                                      |
| `port`       | A read-only port of the application. Throws `PluginPermissionException` when the port is not offered or its permission was not declared. |

### Ports

A port is handed out only for a permission you declared. They are the read ports of the application, the same ones
its own screens use:

| Permission       | Port (`io.github.gerarc.arqueo.domain...`)  | What it gives                                  |
|------------------|---------------------------------------------|------------------------------------------------|
| `READ_MOVEMENTS` | `movement.api.QueryMovementsServicePort`    | Query transactions with filters.               |
| `READ_ACCOUNTS`  | `coverage.api.ListYearsServicePort`         | The years with data.                           |
| `READ_ACCOUNTS`  | `coverage.api.GetYearOverviewServicePort`   | The accounts, statements and gaps of one year. |
| `READ_REPORTS`   | `analytics.api.GetSummaryReportServicePort` | The summary report for a range.                |

Ask for ports **while `register` runs** and keep the reference; calls may take a moment, so make them off the UI
thread in a view (see [Views](views.md)). More ports will be added over time, always read-only and always behind a
permission.

## `Contribution`

```java
public interface Contribution {
    String kind();                  // "parser", "theme", "action", ...

    String id();                    // unique among contributions of the same kind

    default Set<Platform> platforms() {
        return Set.of(Platform.DESKTOP, Platform.WEB);
    }
}
```

The application handles the kinds it knows. The desktop skips a contribution whose `platforms()` does not include
`DESKTOP`. Ids are unique **per kind**: ids the application itself uses are reserved, and two plugins cannot share one.

## Contributions

| Type                                                                                                                | Kind     | Platforms    | Page                                |
|---------------------------------------------------------------------------------------------------------------------|----------|--------------|-------------------------------------|
| `ParserContribution(StatementParser parser)`                                                                        | `parser` | desktop, web | [Parsers](parsers.md)               |
| `ThemeContribution(String id, String label, boolean dark, Map<String,String> colours, Optional<String> desktopCss)` | `theme`  | desktop, web | [Themes](themes.md)                 |
| `ActionContribution(String id, String title, Optional<Shortcut> defaultShortcut, Runnable handler)`                 | `action` | desktop      | [Actions](actions-and-shortcuts.md) |
| `ViewContribution(String id, String title, Supplier<Node> factory)` (module `plugin-api-ui`)                        | `view`   | desktop      | [Views](views.md)                   |

## `PluginPermission`

A declaration of what the plugin needs. It is what the user reads before approving.

| Permission       | Meaning                                              |
|------------------|------------------------------------------------------|
| `READ_MOVEMENTS` | Read transactions.                                   |
| `READ_ACCOUNTS`  | Read accounts and their overview.                    |
| `READ_REPORTS`   | Read computed reports (summary, behaviour, profile). |

## `Platform`

`DESKTOP` and `WEB`. A frontend runs only the contributions that list it.

## Manifest attributes

See [Getting started](getting-started.md#2-the-project). The constants are in `PluginApiConstants`.

## Errors and statuses

| You did                                                                        | Result                                      |
|--------------------------------------------------------------------------------|---------------------------------------------|
| Built for another contract version                                             | Incompatible                                |
| Declared an unknown permission                                                 | Incompatible (it cannot be approved)        |
| Entry class not found, or `register` threw                                     | Failed                                      |
| Contributed nothing                                                            | Failed                                      |
| Used an id already taken for that kind                                         | Conflict (nothing of the plugin is applied) |
| Passed an invalid argument to a contribution (a malformed colour, for example) | Failed                                      |

`Error`s such as a linkage error while loading your classes are caught too: a plugin cannot take Arqueo down.

## Compatibility

Plugins are compiled against `domain` types (for example `StatementParser` and its model), so they depend on the
parts of the domain they use. Within one contract version those types stay source- and binary-compatible. A change
that cannot be compatible raises the contract version, and plugins built for the old one are listed as
*Incompatible* instead of failing in strange ways.

## Next

[Cookbook](cookbook.md) · [Troubleshooting](troubleshooting.md) · [Publishing](publishing.md)
