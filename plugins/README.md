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
