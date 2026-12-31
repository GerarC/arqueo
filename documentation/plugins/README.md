# Plugins

A plugin is a **folder** (a `plugin.json` and a JAR with Java code) that adds something to Arqueo. You drop it into the plugins folder,
approve it in Settings, and it is part of the application at once, without restarting.

## What a plugin can add

| Kind               | What it does                                                                                         | Platforms                           | Guide                               |
|--------------------|------------------------------------------------------------------------------------------------------|-------------------------------------|-------------------------------------|
| Statement parser   | Teaches Arqueo to read a bank or format it does not know.                                            | desktop, web                        | [Parsers](parsers.md)               |
| Colour theme       | A palette of named colours, plus optional CSS to restyle any component.                              | palette: desktop, web; CSS: desktop | [Themes](themes.md)                 |
| Action             | A command with an optional keyboard shortcut the user can rebind.                                    | desktop                             | [Actions](actions-and-shortcuts.md) |
| View               | A screen in the main area, listed in the views menu, that can read data through the granted ports.   | desktop                             | [Views](views.md)                   |
| Event subscription | Is told when something happens in Arqueo, such as an import that ends. Needs the event's permission. | desktop, web                        | [Events](api-reference.md#events)   |
| Exporter / importer | A file format in the export dialog, or statements read from a file that is not a PDF.             | desktop                             | [Formats](formats.md)               |
| Widget             | A key figure, table, chart or calendar described as a **query**: no UI code, drawn by Arqueo.        | desktop, web                        | [Widgets](widgets.md)               |

Besides contributions, a plugin can **read and write your data** through a catalog of entities with scopes checked on
every call: see the [Data API](data-api.md).

> [!NOTE]
> Contract **v4 is in development** (plugins built for v3 still load): the data API, widgets, exporters and importers, isolation of widget-only
> plugins, dependencies and services, texts, the folder layout and `plugin.json` are in. Reports as contributions,
> dashboard widgets, interactive pages and an operating-system sandbox are not built yet.

More kinds arrive the same way: a new contribution type, handled by the system that owns it.
One plugin can contribute several things at once, of any kind, and keep its own
[settings](api-reference.md#pluginsettings) between runs.

### Which guide do I need?

```mermaid
flowchart TD
    Q{"What do you<br/>want to do?"}
    Q --> P["Read a bank or format<br/>Arqueo does not know"] --> PG["Parsers"]
    Q --> T["Change how it looks"] --> TG["Themes"]
    Q --> A["Run a command<br/>with a shortcut"] --> AG["Actions and shortcuts"]
    Q --> V["Show my own screen<br/>or use my data"] --> VG["Views"]
    Q --> N["Not sure,<br/>or a bit of everything"] --> CG["Cookbook"]
```

Each box above is a page of this guide: [Parsers](parsers.md), [Themes](themes.md),
[Actions and shortcuts](actions-and-shortcuts.md), [Views](views.md), [Cookbook](cookbook.md).

New here? Read [Getting started](getting-started.md), then pick a recipe in the [Cookbook](cookbook.md).

## How it works

```mermaid
flowchart TD
    A["Plugins folder\none folder per plugin"] --> B["Read the manifest only\n(no plugin code runs)"]
    B --> C{"Approved?\n(SHA-256 of the file)"}
    C -- no --> D["Pending approval\nlisted in Settings"]
    C -- yes --> E["Own class loader\ncreate entry class, call register()"]
    E --> F{"Contributions\nvalid?"}
    F -- no --> G["Failed or Conflict\nreported, nothing applied"]
    F -- yes --> H["Each contribution goes to the\nsystem that owns its kind"]
    H -- "revoked, or file gone\n(no restart)" --> I["unregister(), contributions\nand ports withdrawn"]
```

1. **Discovery.** At start, and whenever you press *Look again* in *Settings → Plugins*, Arqueo lists the folders
   of the plugins folder and reads each `plugin.json`. No plugin code runs at this point.
2. **Approval.** Nothing external runs until you approve that exact file in *Settings → Plugins*. The approval is
   bound to the SHA-256 of the whole plugin folder: change one byte of any file and the plugin is pending again.
3. **Loading.** An approved plugin gets its own class loader (the application's loader is its parent). Arqueo
   creates the entry class and calls `register(context)` once; the plugin calls `context.contribute(...)`.
4. **Routing.** Each contribution goes to the system that handles its kind (the parser registry, the theme
   manager, the shortcut registry). The systems do not know about each other, so they cannot interfere.
5. **Isolation.** A plugin that fails, is incompatible or clashes is reported with a reason and skipped. Its
   contributions are applied **all or none**. A bad plugin never prevents Arqueo from starting.

6. **Stopping.** Revoking a plugin, or removing or replacing its file and pressing *Look again*, stops it at once:
   Arqueo calls `unregister()`, withdraws everything it contributed and the ports it was given (a kept reference
   then refuses every call) and closes its class loader. A view of it that was on screen goes back to the accounts
   view, and a theme of it that was in use goes back to the default theme.

Approving starts a plugin and revoking stops it while Arqueo runs. A new JAR in the folder appears after *Look
again*.

## Where plugins live

A folder called `plugins` next to the database:

| System  | Folder                                                                    |
|---------|---------------------------------------------------------------------------|
| Windows | `%LOCALAPPDATA%\Arqueo\plugins`                                           |
| Linux   | `$XDG_DATA_HOME/arqueo/plugins` (usually `~/.local/share/arqueo/plugins`) |

*Settings → Plugins* shows the exact path. The file `approved-plugins.txt` **next to** the plugins folder (not inside it) records your
approvals (a hash and the plugin id per line); it is local to the machine and is never shared. Each plugin's own
settings live in `plugin-data/<id>/` next to it.
The demo mode never loads external plugins.

## The architecture of the contract

The plugin contract is a **port** of Arqueo, and it is built like every other part of the project: hexagonal. It has
its own small model and depends on nothing; Arqueo translates between it and the domain at its edge.

```mermaid
flowchart LR
    subgraph plugin["Your plugin (a JAR)"]
        P["ArqueoPlugin<br/>StatementParser<br/>Views, actions, themes"]
    end
    subgraph contract["plugin-api (the contract)"]
        direction TB
        SPI["spi: what you implement<br/>(interfaces only)"]
        API["api: what you call<br/>(read ports)"]
        MOD["model: plain records<br/>(contributions too)"]
    end
    subgraph app["Arqueo"]
        direction TB
        HOST["plugin-host<br/>loads plugins, adapts parsers"]
        GW["plugin-gateway<br/>serves the read ports"]
        CORE["application + domain"]
    end
    P -->|implements| SPI
    P -->|calls| API
    SPI --> MOD
    API --> MOD
    HOST -->|adapts| SPI
    GW -->|implements| API
    HOST --> CORE
    GW --> CORE
```

- **`api` and `spi` hold interfaces only.** In `api` Arqueo implements and your plugin calls; in `spi` your plugin
  implements and Arqueo calls (`ArqueoPlugin`, `StatementParser`). A plugin uses both because it sits on both sides.
  Everything you hand over or get back is data and lives in `model`: every contribution (`ParserContribution`,
  `ThemeContribution`, `ActionContribution`, `ViewContribution`) is a record there.
- **Your plugin sees the contract and nothing else.** Arqueo loads it with a class loader that shows it the Java
  platform, JavaFX and `pluginapi`. The domain, the application and the adapters are invisible, so a plugin can't
  depend on them even by accident.
- **Arqueo translates in both directions.** What you return from a parser becomes a statement of the domain (and
  Arqueo verifies that it reconciles); what you read through a port is the domain data turned into plain records, by
  the same use cases the screens of Arqueo use.
- **Arqueo can change inside** without breaking you: the contract is versioned and is the only thing that can.
- **The contract can be published on its own**, since it has no dependencies.

## The philosophy of the API

- **Plugins talk to an API, never to storage.** A plugin can ask the application for read-only ports; it never
  receives a database connection or a file handle of the application. The same ports are what a future web version
  exposes as its REST API, so a plugin written for the desktop does not depend on how data is stored.
- **Declared permissions.** A plugin declares what it needs (`READ_MOVEMENTS`, `READ_ACCOUNTS`,
  `READ_REPORTS`) in its manifest. You see the list before approving, and the application only hands over the
  ports that match what was declared. Read [Security](security.md) to understand the limits of this.
- **Platform-aware.** Every contribution says where it can run. The desktop skips what does not list it.

## Statuses

| Status           | Meaning                                                                                                                       |
|------------------|-------------------------------------------------------------------------------------------------------------------------------|
| Loaded           | Approved and registered.                                                                                                      |
| Pending approval | Found, but you have not approved this exact file. Nothing ran.                                                                |
| Incompatible     | Built for another version of the plugin contract, or asks for a permission this version does not know. It cannot be approved. |
| Conflict         | Something it adds uses an id that is already taken (by Arqueo or by another plugin).                                          |
| Failed           | The manifest is unreadable, the entry class is missing, `register` threw an exception, or it added nothing.                   |

## Continue with

| I want to                            | Page                                                    |
|--------------------------------------|---------------------------------------------------------|
| Build and install my first plugin    | [Getting started](getting-started.md)                   |
| Copy a snippet that does what I need | [Cookbook](cookbook.md)                                 |
| Read a complete, working plugin      | [Examples](examples.md)                                 |
| Test and debug it                    | [Testing and debugging](testing-and-debugging.md)       |
| Understand an error                  | [Troubleshooting](troubleshooting.md)                   |
| Depend on plugins, offer services, texts, dev mode, testkit | [Collaboration](collaboration.md) |
| Run a plugin in its own process      | [Isolation](isolation.md)                               |
| Read and write the user's data      | [Data API](data-api.md) and [Widgets](widgets.md)       |
| Look up an exact type                | [API reference](api-reference.md)                       |
| Share it safely                      | [Publishing](publishing.md) and [Security](security.md) |
