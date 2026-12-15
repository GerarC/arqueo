# Example plugins

This folder holds plugins that are built **with** the repository but are not part of the application: nothing in
`domain`, `application`, `infrastructure` or `libs` depends on them, and the application never loads them by itself.
They exist to show how a plugin is written and to be copied.

| Plugin | What it shows |
|---|---|
| [`example`](example) | One of every kind of contribution: a parser for a made-up statement format, a dark theme with its own stylesheet, an action with a default shortcut, and a view that reads the years with data through a port. Every value in it is invented. |
| [`theme-forest`](theme-forest) | A dark green theme made only of a palette. |
| [`year-gaps`](year-gaps) | A view that lists, per year and account, how many periods the statements leave uncovered (permission `READ_ACCOUNTS`). |
| [`copy-date`](copy-date) | An action, `Ctrl+Alt+D`, that copies today's date to the clipboard. |
| [`spending-overview`](spending-overview) | Headless widgets (no UI code) over the data catalog, run in a child JVM: stored movements, net of the latest month and budgets exceeded (the `summary` and `budget` datasets), a spending calendar and an amount per month. The user adds them to *My panel*. |
| [`file-formats`](file-formats) | An importer for CSV statements and an exporter that writes Markdown tables. |
| [`budget-watch`](budget-watch) | Events, settings and status: tells the user when a budget is exceeded (`BudgetExceeded`), with a settings section to silence it or lower its level and a status item with the number of budgets over their cap. |
| [`keyword-classifier`](keyword-classifier) | Writing safely: after an import it classifies, in one `saveAll` batch, the movements whose description contains a keyword. The classification has the origin `PLUGIN`; a big batch waits for the user's answer. |

The `example` plugin also adds a settings section and a status item; `budget-watch` and `keyword-classifier` are tested
with `FakePluginContext` from `libs/plugin-testkit` (settings, notices and events included), the way a plugin author can.

## Try it

```bash
./gradlew :plugins:example:jar   # or :plugins:theme-forest:jar, :plugins:year-gaps:jar, :plugins:copy-date:jar
```

Copy `plugins/example/build/libs/arqueo-example-plugin.jar` into the `plugins` folder next to the database
(*Settings → Plugins* shows the folder), start Arqueo, approve the plugin in *Settings → Plugins* and restart. You
get a "Dusk (example)" theme in *Settings → General*, a view called "Example overview" in the views menu and the
action "Example plugin: show a notice" (`Ctrl+Alt+E`) in *Settings → Shortcuts*.

## Make your own

Copy the `example` folder, change the package, the ids and the manifest in `build.gradle.kts`, and keep only the
contributions you need. The step-by-step guide is in [documentation/plugins](../documentation/plugins/README.md).
