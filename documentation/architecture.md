# Architecture

Arqueo is a hexagonal ("ports and adapters") application. The rule is one line:

```
domain  <-  application  <-  infrastructure
```

Dependencies only point inwards. ArchUnit tests fail the build when the rule is broken, so it is a fact about the
code and not a wish.

On top of that, the program is a **microkernel**: a small kernel that loads, orders, connects and stops plugins, and
plugins that are the features, the adapters and the screens. The hexagonal rule applies inside each plugin; the section
[The microkernel](#the-microkernel) describes how plugins meet.

```mermaid
flowchart LR
    subgraph entry["Entry points"]
        UI["javafx\n(composition root)"]
        GW["plugin-gateway\n(what plugins read)"]
    end
    subgraph app["application\n(features/&lt;f&gt;/plugin)"]
        UC["Use cases\n(*UseCase)"]
    end
    subgraph dom["domain\n(features/&lt;f&gt;/api)"]
        API["api\n(*ServicePort)"]
        SPI["spi\n(*CommandPort, *QueryPort, ...)"]
        MODEL["model, exceptions, utils"]
    end
    subgraph driven["Driven adapters"]
        PDF["pdf-pdfbox"]
        PARSERS["parsers-bancolombia, parsers-nu,\nparsers-accival, parsers-certificate"]
        SQL["persistence-sqlite"]
        HOST["plugin-host"]
        OTHER["secrets, export,\ntax-parameters"]
    end
    UI --> API
    GW --> API
    UC -- implements --> API
    UC --> SPI
    PDF -- implements --> SPI
    PARSERS -- implements --> SPI
    SQL -- implements --> SPI
    HOST -- implements --> SPI
    OTHER -- implements --> SPI
```

## The layers

| Layer                              | Contains                                                                                                                          | May depend on           |
|------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------|-------------------------|
| `domain` (`features/<f>/api`)      | The canonical model, the input ports (`api`), the output ports (`spi`), the contracts other features contribute to (`extension`), domain exceptions, pure helpers. No framework.            | nothing                 |
| `application` (`features/<f>/plugin`) | One use case per operation, implementing an `api` port using only `spi` ports. The tax and profile calculations live here. The feature's `<Feature>Plugin` builds them from kernel services. | `domain`                |
| `infrastructure/driven-adapters/*` | Implementations of `spi` ports: PDF extraction, parsers, SQLite, secrets, export, tax-parameter templates, the plugin host.       | `domain`                |
| `infrastructure/entry-points/*`    | Things that drive the use cases through `api` ports: the JavaFX desktop UI, and the plugin gateway that serves what plugins read. | `domain`, `application` |

Since the microkernel (see below) `domain` and `application` are no longer Gradle modules of their own: each feature has a
`features/<f>/api` module (packages `domain.<f>.*`) and a `features/<f>/plugin` module (packages `application.<f>.*`), and
the rule above is enforced between them. Adapters never depend on each other. The only place where everything meets is the composition root in
`javafx/app`, which starts the kernel; the kernel builds the objects by constructor injection. More rules keep the roles apart, and
ArchUnit checks them:

- **Only use cases call `spi` ports.** An entry point drives `api` ports; outside the composition root it knows no
  `spi` port and no driven adapter. A driven adapter uses no `spi` port except the ones its own module implements:
  the PDF extractor, for example, opens a file with the one password it is given, and the order in which known
  passwords are tried and the user is asked lives in `application`.
- **A feature is used only through its public contracts.** `api` and `extension`, the models that travel through them
  and its constants; its `spi`, helpers and use cases are its own.
- **A port and a contribution are different things.** `spi` is a port that an adapter (or the running program) implements.
  `extension` is a contract another feature implements and contributes to the feature that declares it: the datasets and
  writers of the data feature, for example. Adapters and entry points never touch `extension`.
- **Developer tools live in `tools/`**, outside the application. Each tool is its own small composition root, so it
  may wire adapters directly; nothing in the application depends on a tool.

## The microkernel

The kernel knows plugins, not Arqueo: it imports no type about money, statements, accounts, SQL or JavaFX
(`KernelArchitectureTest` fails the build if it does). It lives in `features/shared/plugin` (the engine) and
`features/shared/api` (the contracts and the shared financial vocabulary).

```mermaid
flowchart LR
    subgraph kernel["Kernel (features/shared)"]
        SVC["Typed services\nprovide"]
        EXT["Extension points\ncontribute / listen"]
        EVT["Events\npublish / subscribe"]
    end
    FEAT["Feature plugins\n(use cases)"] -- "provide use cases" --> SVC
    PERS["persistence-sqlite plugin"] -- "provide storage ports" --> SVC
    NU["Parser plugins\n(parsers-bancolombia, parsers-nu, ...)"] -- "contribute statement.parser" --> EXT
    SCREENS["ui-* plugins\n(screens)"] -- "contribute ui.module" --> EXT
    FEAT -- "publish" --> EVT
```

A plugin reaches other plugins only through these three doors.

- **Plugin.** An entry class (`<Feature>Plugin`) found with `ServiceLoader`, with a descriptor: id, version, name and trust level.
  In `configure` it only declares what it offers, naming the class that does it. The constructor of that class says what it
  needs; the kernel reads it (reflection, once, at startup), starts the plugins in dependency order and stops them in reverse.
- **Three ways to talk, and no other.** Typed services (`provide`: the type asked for in a constructor
  is the dependency), extension points (`contribute` / `listen` / `collect`: parsers and screens are contributed to one), and synchronous events (`publish` /
  `subscribe`). A plugin never depends on another plugin's implementation: Gradle and ArchUnit enforce it.
- **A feature is two modules:** `features/<f>/api` (model, ports, events) and `features/<f>/plugin` (use cases and the plugin
  class). Adapters (SQLite, PDF, secrets, export, one parser module per institution) are plugins too.
- **Host services.** What only the running program can build (the PDF password prompt, the keybinding registry, the pending
  writes) enters before the kernel starts and is available to every plugin.
- **Data ownership.** Every table has one owner plugin (`TableOwnershipTest`); a plugin that needs tables of its own gets a private
  SQLite file with its own versioned migrations; foreign keys only point to owners below.
- **Screens are plugins.** The window (`ui-shell`) only draws a frame: top bar, side panels, view switcher and command palette.
  Each screen (`ui-summary`, `ui-workbench`, `ui-settings`, ...) is a module that contributes a `UiModuleFactory` to the
  `ui.module` extension point and fills slots: views, sidebar, right panel, top bar items, tools menu, bottom bar, commands,
  settings sections, lifecycle hooks. Adding a screen is one module and one line in `META-INF/services`.
- **User plugins** (third-party JARs, contract v3) use the same descriptor and extension points but run behind approvals,
  scopes, audit and limits; that runtime (`UserPluginRuntime`) is an entry point that consumes kernel services.
- **Composition root.** `ArqueoComposition` starts the kernel with the host services and the user-plugin runtime and answers the
  screens from the kernel's services. It builds no use case itself.

## Package structure

Feature first, role second:

```
domain.<feature>.{model, api, spi, extension, exception, utils}
application.<feature>.{usecase, service, extension, utils}
infrastructure.drivenadapters.<adapter>.<feature>.{adapter, mapper, repository, ...}
infrastructure.entrypoints.<adapter>.<feature>.{controller, presenter, viewmodel, mapper, ...}
```

Naming carries meaning: an input port is `<Verb><Noun>ServicePort` (one method), its implementation is
`<Verb><Noun>UseCase`, and persistence is split into `<Noun>CommandPort` (writes) and `<Noun>QueryPort` (reads).

## The model

- The unit of input is a `SourceDocument`; `Statement` is sealed into account, card, fund and portfolio
  statements.
- Every figure carries a `SourceRef` (file hash, page, line). Every statement has a reconciliation status.
- Transfers between your own accounts (and card payments, and transfers to funds) are flagged so they count as
  neither income nor expense.
- Extracted data is an immutable fact keyed by the document hash. Anything you can edit (aliases, categories,
  rules, shortcuts) is versioned and soft-deleted.

## Importing a statement

```mermaid
sequenceDiagram
    participant U as User
    participant UI as javafx
    participant UC as ImportStatementsUseCase
    participant X as PdfTextExtractor (PDFBox)
    participant P as StatementParserRegistry
    participant S as Parser
    participant DB as Persistence (SQLite)
    U->>UI: drops PDF files
    UI->>UC: importStatements(files)
    UC->>X: extract text with coordinates
    X-->>UC: ExtractedDocument
    UC->>P: find the parser (by content)
    P->>S: supports(document)?
    S-->>P: yes
    UC->>S: parse(document)
    S-->>UC: statements, reconciled (or an error)
    UC->>DB: save (immutable, keyed by hash)
    UC-->>UI: result per file
```

Extraction keeps the position of every word (a `PDFTextStripper` subclass working with `TextPosition`), and
columns are assigned by x position relative to the header. Parser detection is based on content, never on file
names.

## Local-first and sync-ready

The database is designed so a future sync service needs no migration of the model: client-generated UUIDs,
`createdAt` / `updatedAt` / `version` on every entity, soft deletes, and an outbox table. A `RemoteSyncPort`
exists with a disabled implementation. Nothing leaves the machine today.

## Plugins

The contract plugins compile against, `libs/plugin-api`, has its own model and **no dependency on the domain**.
Two modules stand between it and the rest of the application, one on each side of the hexagon:

- **`plugin-host` is a driven adapter.** It implements the `PluginCatalogPort` and the approval port from `domain`,
  loads each approved plugin with a class loader that shows it nothing but the contract, and adapts what plugins
  implement: a plugin parser becomes a domain `StatementParser`, and what it returns is verified for reconciliation
  like any other statement. It never reads data.
- **`plugin-gateway` is an entry point.** A plugin that reads data drives the application the same way the UI does, so
  the read ports of the contract are served here, by controllers that call the application's own `api` ports and
  turn the result into the contract's plain records. No use case exists for plugins alone.

Every read port of the contract names the permission it needs with `@RequiresPermission`. `PluginGateway.ports()`
lists one controller per port, and the composition root hands them all to the host, which reads the port and its
permission from the object itself. Adding a read port therefore takes three things: the interface and its records in
`libs/plugin-api`, a controller and its mapper in `plugin-gateway`, and its entry in `ports()`. A test fails the
build when a port of the contract has no controller. The permissions exist only in the contract; the domain keeps
the names a plugin declared as plain text, and the UI translates them.

The composition root loads the approved plugins at start and routes each kind of contribution to the system that owns
it through one `ContributionHandler` per kind (parsers to the parser registry, themes to the theme manager, actions to
the shortcut registry, event subscriptions to the event bus), so the systems stay independent and a new kind is one
more handler. The host refuses a kind no handler takes, and a contribution whose type names a permission
(`@RequiresPermission`) the plugin did not declare.

Plugins can also be told about what happens through one event bus. A use case publishes a `DomainEvent` (such as
`ImportEnded`) to the domain port `EventPublisherPort`; the host's `EventBusAdapter` turns it, in one mapper, into the
contract's event (such as `ImportFinished`, counts only) and gives it to the subscriptions of that type. A listener that
fails is logged and never fails the work that published. A new event is a contract record, a domain record, one case
in the mapper and the call that publishes it. Each plugin also has its own settings (`PluginContext.settings()`), a
properties file per entry class in `plugins/settings`, outside the database, behind the same revocable proxy as the
ports.

Plugins also start and stop while the application runs: approving or revoking one goes through
`SetPluginApprovalUseCase` to the host's `PluginRuntimePort`, and `RescanPluginsUseCase` looks at the folder again.
After every change the host tells the composition root, which takes the contributions in use again (the parser
registry reads a live list) and tells the window, which updates the views, themes and shortcuts. See [Plugins](plugins/README.md).

## Frontend-neutral on purpose

`domain` and `application` contain no JavaFX, no operating-system code and no user-facing text: exceptions carry a
code and parameters and the frontend translates them. A shortcut is a neutral text (`ctrl+shift+KeyK`), a theme
is a palette of named colours. A web frontend can therefore reuse the same ports and data.

## Internationalisation

All code, comments, logs and documentation are in English. User-visible text lives in
`messages_en.properties` and `messages_es.properties`. Each UI module ships its own pair and registers it in
`META-INF/arqueo/message-bundles`, so a new screen never edits another module's texts (`MessageBundles` merges them at
run time). A test fails when the two files of a pair differ in keys or a key is defined twice, and another when an error
code has no translation. Presentation formats (numbers, dates, currency) are independent of the UI
language, and each parser defines its own locale: there is no global locale.

## Module map

| Module                                                  | Role                                                                                           |
|---------------------------------------------------------|------------------------------------------------------------------------------------------------|
| `features/shared/api`, `features/shared/plugin`         | The kernel: plugin contracts, shared vocabulary and storage ports; the engine.                 |
| `features/<feature>/api`                                | Model, ports (`*ServicePort`, `spi`), exceptions of one feature.                               |
| `features/<feature>/plugin`                             | The use cases of the feature and its plugin class.                                             |
| `infrastructure/driven-adapters/pdf-pdfbox`             | PDF text extraction with coordinates.                                                          |
| `infrastructure/driven-adapters/parsers-*`              | One plugin module per institution: `parsers-bancolombia`, `parsers-nu`, `parsers-accival`, and `parsers-certificate` (Form 220). |
| `infrastructure/driven-adapters/persistence-sqlite`     | Repositories and versioned migrations on SQLite; the persistence plugin.                       |
| `infrastructure/driven-adapters/plugin-host`            | Loads and isolates approved user-plugin JARs.                                                  |
| `infrastructure/driven-adapters/secrets`                | Secret storage.                                                                                |
| `infrastructure/driven-adapters/tax-parameters`         | Per-year tax parameter templates.                                                              |
| `infrastructure/driven-adapters/export`                 | CSV / XLSX export.                                                                             |
| `infrastructure/entry-points/javafx/app`                | Launcher, composition root, user-plugin runtime and the jpackage build.                        |
| `infrastructure/entry-points/javafx/ui-core`            | The screen contract (`UiModule`, slots) and the host services screens use.                     |
| `infrastructure/entry-points/javafx/ui-shell`           | The window frame only.                                                                         |
| `infrastructure/entry-points/javafx/ui-*`               | One module per screen: workbench, importing, privacy, settings, keybinding, plugins, audit, summary, portfolio, behaviour, recurring, profile, planning, transfers, tax, classification. |
| `infrastructure/entry-points/plugin-gateway`            | The read ports user plugins call, served from the use cases.                                   |
| `libs/ui-kit`                                           | Shared JavaFX look and feel, charts, themes.                                                   |
| `libs/plugin-api`, `plugin-api-ui`, `plugin-runner`, `plugin-testkit` | The contract between the application and user plugins, and their tooling.        |
| `architecture`                                          | ArchUnit rules for every layer and for the kernel.                                             |
| `tools/fixtures`                                        | Test tooling for anonymised fixtures (not shipped).                                            |
| `tools/diagnostics`                                     | Developer diagnostics for extraction, parsing and import (not shipped).                        |

## Adding a feature, a parser or a screen

Nothing existing is edited. `settings.gradle.kts` includes every folder that matches the layout and holds a
`build.gradle.kts`, and the `app` module adds them to its class path by path:

| You add | Folder | Picked up as |
|---|---|---|
| A feature | `features/<f>/api` and `features/<f>/plugin` | `Plugin` found by `ServiceLoader` |
| A bank parser | `infrastructure/driven-adapters/parsers-<name>` | `Plugin` contributing to `statement.parser` |
| A screen | `infrastructure/entry-points/javafx/ui-<name>` | `Plugin` contributing to `ui.module`, texts in its own bundle |

Each module registers its `Plugin` in `META-INF/services/io.github.gerarc.arqueo.domain.shared.spi.Plugin`.
