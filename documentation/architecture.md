# Architecture

Arqueo is a hexagonal ("ports and adapters") application. The rule is one line:

```
domain  <-  application  <-  infrastructure
```

Dependencies only point inwards. ArchUnit tests fail the build when the rule is broken, so it is a fact about the
code and not a wish.

```mermaid
flowchart LR
    subgraph entry["Entry points"]
        UI["ui-javafx\n(composition root)"]
    end
    subgraph app["application"]
        UC["Use cases\n(*UseCase)"]
    end
    subgraph dom["domain"]
        API["api\n(*ServicePort)"]
        SPI["spi\n(*CommandPort, *QueryPort, ...)"]
        MODEL["model, exceptions, utils"]
    end
    subgraph driven["Driven adapters"]
        PDF["pdf-pdfbox"]
        PARSERS["statement-parsers"]
        SQL["persistence-sqlite"]
        HOST["plugin-host"]
        OTHER["secrets, export,\ntax-parameters"]
    end
    UI --> API
    UC -- implements --> API
    UC --> SPI
    PDF -- implements --> SPI
    PARSERS -- implements --> SPI
    SQL -- implements --> SPI
    HOST -- implements --> SPI
    OTHER -- implements --> SPI
```

## The layers

| Layer                              | Contains                                                                                                                    | May depend on           |
|------------------------------------|-----------------------------------------------------------------------------------------------------------------------------|-------------------------|
| `domain`                           | The canonical model, the input ports (`api`), the output ports (`spi`), domain exceptions, pure helpers. No framework.      | nothing                 |
| `application`                      | One use case per operation, implementing an `api` port using only `spi` ports. The tax and profile calculations live here.  | `domain`                |
| `infrastructure/driven-adapters/*` | Implementations of `spi` ports: PDF extraction, parsers, SQLite, secrets, export, tax-parameter templates, the plugin host. | `domain`                |
| `infrastructure/entry-points/*`    | Things that drive the use cases through `api` ports. Today: the JavaFX desktop UI.                                          | `domain`, `application` |

Adapters never depend on each other. The only place where everything meets is the composition root in
`ui-javafx`, which wires the objects by hand with constructor injection.

## Package structure

Feature first, role second:

```
domain.<feature>.{model, api, spi, exception, utils}
application.<feature>.{usecase, utils}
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
    participant UI as ui-javafx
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

## The plugin host

Plugins are a driven adapter like any other: `plugin-host` implements the `PluginCatalogPort` and the approval
port from `domain`. The contract plugins compile against, `libs/plugin-api`, is a port of its own with its own model
and **no dependency on the domain**: the host translates between the two (what a plugin parser returns becomes a
domain statement that is verified for reconciliation; what a plugin reads is the domain turned into plain records),
and each plugin is loaded with a class loader that shows it nothing but the contract. The composition root
loads the approved plugins at start and routes each kind of contribution to the system that owns it (parsers to
the parser registry, themes to the theme manager, actions to the shortcut registry), so the systems stay
independent. See [Plugins](plugins/README.md).

## Frontend-neutral on purpose

`domain` and `application` contain no JavaFX, no operating-system code and no user-facing text: exceptions carry a
code and parameters and the frontend translates them. A shortcut is a neutral text (`ctrl+shift+KeyK`), a theme
is a palette of named colours. A web frontend can therefore reuse the same ports and data.

## Internationalisation

All code, comments, logs and documentation are in English. User-visible text lives in
`messages_en.properties` and `messages_es.properties`; a test fails when the two files differ in keys, and another
when an error code has no translation. Presentation formats (numbers, dates, currency) are independent of the UI
language, and each parser defines its own locale: there is no global locale.

## Module map

| Module                                              | Role                                                  |
|-----------------------------------------------------|-------------------------------------------------------|
| `domain`                                            | Model, ports, exceptions.                             |
| `application`                                       | Use cases.                                            |
| `infrastructure/driven-adapters/pdf-pdfbox`         | PDF text extraction with coordinates.                 |
| `infrastructure/driven-adapters/statement-parsers`  | One parser per statement format; the Form 220 parser. |
| `infrastructure/driven-adapters/persistence-sqlite` | Repositories and versioned migrations on SQLite.      |
| `infrastructure/driven-adapters/plugin-host`        | Loads and isolates approved plugin JARs.              |
| `infrastructure/driven-adapters/secrets`            | Secret storage.                                       |
| `infrastructure/driven-adapters/tax-parameters`     | Per-year tax parameter templates.                     |
| `infrastructure/driven-adapters/export`             | CSV / XLSX export.                                    |
| `infrastructure/entry-points/ui-javafx`             | The desktop UI and the composition root.              |
| `libs/ui-kit`                                       | Shared JavaFX look and feel, charts, themes.          |
| `libs/plugin-api`                                   | The contract between the application and its plugins. |
| `tools/fixtures`                                    | Test tooling for anonymised fixtures (not shipped).   |
