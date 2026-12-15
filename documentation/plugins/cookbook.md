# Cookbook

Recipes for the things people usually want. Each is complete enough to paste into `register`; the guides linked from
each one explain the details. Ids are always yours: prefix them (`example.` below).

> [!NOTE]
> Imports are left out to keep the snippets short. Contributions are in `io.github.gerarc.arqueo.pluginapi.contribution`
> (`ViewContribution` in `...pluginapi.ui`), ports and models in `io.github.gerarc.arqueo.domain.<feature>.api` and
> `.model` (see the [ports table](api-reference.md#ports)), `PluginPermission` in `...domain.plugin.model`.

| I want to... | Recipe |
|---|---|
| Change the colours | [1](#1-a-palette-only-theme) |
| Restyle components, not just colours | [2](#2-a-theme-with-css) |
| Run something with a shortcut | [3](#3-an-action-with-a-default-shortcut) |
| Run something with no default shortcut | [4](#4-an-action-the-user-binds-themselves) |
| Show my own screen | [5](#5-a-view-that-loads-data-in-the-background) |
| List transactions | [6](#6-read-transactions) |
| Show totals of a period | [7](#7-read-the-summary-report) |
| Read a bank Arqueo does not know | [8](#8-a-statement-parser) |
| Add several things in one plugin | [9](#9-several-contributions-in-one-plugin) |
| Work with what the user allowed | [10](#10-degrade-gracefully-without-a-permission) |
| Ship a file (CSS, image) inside the JAR | [11](#11-bundle-a-resource) |
| Use a third-party library | [12](#12-use-a-library) |

## 1. A palette-only theme

```java
context.contribute(new ThemeContribution("example.night", "Night", true, Map.ofEntries(
        Map.entry("background", "#0f1419"), /* ...the other 12 names... */ Map.entry("danger", "#f07178"))));
```

All 13 names are required; the 6 chart colours are optional. See [Themes](themes.md#the-palette).

## 2. A theme with CSS

The palette gives the colours; the CSS changes everything else. It is applied after Arqueo's own styles, so your
rules win.

```java
String css = """
        .button, .menu-button { -fx-background-radius: 12; -fx-border-radius: 12; }
        .uk-card              { -fx-background-radius: 14; }
        .label                { -fx-font-family: "Inter"; }
        """;
context.contribute(new ThemeContribution("example.round", "Round", true, colours, Optional.of(css)));
```

Handy selectors and variables are in [Themes → What you can target](themes.md#what-you-can-target).

## 3. An action with a default shortcut

```java
context.contribute(new ActionContribution("example.copy-date", "Copy today's date",
        Optional.of(Shortcut.parse("ctrl+alt+KeyD")), () -> {
            ClipboardContent content = new ClipboardContent();
            content.putString(LocalDate.now().toString());
            Clipboard.getSystemClipboard().setContent(content);
        }));
```

The handler runs on the UI thread: return quickly. If the shortcut is already taken the action starts without one.
See [Actions and shortcuts](actions-and-shortcuts.md).

## 4. An action the user binds themselves

```java
context.contribute(new ActionContribution("example.tidy", "Tidy my notes", Optional.empty(), this::tidy));
```

It appears in *Settings → Shortcuts* with no key. The user decides.

## 5. A view that loads data in the background

Never block the UI thread: load off it, update on it.

```java
ListYearsServicePort years = context.port(ListYearsServicePort.class);       // needs READ_ACCOUNTS

context.contribute(new ViewContribution("example.years", "Years", () -> {
    Label info = new Label("Loading...");
    Thread.startVirtualThread(() -> {
        int count = years.listYears().size();                                 // off the UI thread
        Platform.runLater(() -> info.setText("Years with data: " + count));   // back on it
    });
    return new VBox(12, new Label("Hello from a plugin"), info);
}));
```

A refresh button is the same code behind `button.setOnAction(...)`. See [Views](views.md).

## 6. Read transactions

Needs `READ_MOVEMENTS`.

```java
QueryMovementsServicePort movements = context.port(QueryMovementsServicePort.class);

// later, off the UI thread:
MovementQuery query = new MovementQuery(Optional.empty(),                       // all accounts
        new DateRange(LocalDate.of(2031, 1, 1), LocalDate.of(2031, 12, 31)),
        MovementFilter.none());
MovementList result = movements.queryMovements(query);
for (MovementView row : result.rows()) {
    // row.date(), row.amount() (Money: BigDecimal + currency), row.description(), row.type(), row.internalTransfer()
}
if (result.truncated()) { /* more rows exist than were returned */ }
```

`amount` is signed (negative leaves the account). Internal transfers are flagged: skip them when you sum income and
expense.

## 7. Read the summary report

Needs `READ_REPORTS`.

```java
GetSummaryReportServicePort summary = context.port(GetSummaryReportServicePort.class);

SummaryReport report = summary.getSummaryReport(new SummaryQuery(Currency.getInstance("USD"),
        new DateRange(LocalDate.of(2031, 1, 1), LocalDate.of(2031, 12, 31))));
Money net = report.totals().net();                  // also income(), expense()
report.monthly();                                   // month by month
report.topOutflows();                               // the largest expenses
report.savingsRate();                               // Optional<BigDecimal>
```

## 8. A statement parser

```java
context.contribute(new ParserContribution(new MyBankSavingsParser()));
```

`MyBankSavingsParser implements StatementParser`: `supports` recognises the content, `parse` returns reconciled
statements or throws. A complete, tested one for an invented format is in
[`plugins/example`](../../plugins/example/src/main/java/io/github/gerarc/arqueo/example/parser/ExampleStatementParser.java).
Read [Parsers](parsers.md) before writing your own.

## 9. Several contributions in one plugin

```java
@Override
public void register(PluginContext context) {
    context.contribute(new ThemeContribution(...));
    context.contribute(new ActionContribution(...));
    context.contribute(new ViewContribution(...));
}
```

They are applied **all or none**: if one clashes with an existing id, the whole plugin is a *Conflict* and nothing is
applied.

## 10. Degrade gracefully without a permission

The user sees the permissions you declare, but you can still be defensive:

```java
if (context.granted().contains(PluginPermission.READ_REPORTS)) {
    GetSummaryReportServicePort summary = context.port(GetSummaryReportServicePort.class);
    // contribute the view that needs it
} else {
    // contribute a simpler one, or nothing
}
```

`context.port(...)` throws `PluginPermissionException` for a port you did not declare, which would make the plugin
*Failed*.

## 11. Bundle a resource

Anything in `src/main/resources` ends up in the JAR. Read it with your own class, not the context class loader:

```java
try (InputStream in = MyPlugin.class.getResourceAsStream("/my-theme.css")) {
    String css = new String(in.readAllBytes(), StandardCharsets.UTF_8);
}
```

The [example theme](../../plugins/example/src/main/java/io/github/gerarc/arqueo/example/theme/ExampleThemes.java) does
exactly this.

## 12. Use a library

Put it **inside your JAR** (a fat JAR) and keep it private: your plugin has its own class loader, so your copy never
clashes with Arqueo's or another plugin's. Do not bundle the Arqueo contract JARs.

```kotlin
tasks.jar {
    from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) })
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}
```

> [!WARNING]
> Everything you bundle is code the user approves with the hash of the whole file. Bundle only what you need, and say
> so in your description.

## Next

[Testing and debugging](testing-and-debugging.md) · [Examples](examples.md) · [Troubleshooting](troubleshooting.md)
