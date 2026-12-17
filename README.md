<div align="center">

# Arqueo

**Know what your money really did.**

A local-first desktop app that reads the bank statements your institutions send you and turns them into a
validated history, a working income-tax report and a financial profile, with every number traceable to the page it
came from.

[![License: AGPL v3](https://img.shields.io/badge/license-AGPL--3.0-blue.svg)](LICENSE)
![Java 25](https://img.shields.io/badge/Java-25-orange.svg)
![Offline first](https://img.shields.io/badge/runs-100%25%20offline-success.svg)
![No telemetry](https://img.shields.io/badge/telemetry-none-success.svg)

[Documentation](documentation/README.md) ·
[Philosophy](documentation/philosophy.md) ·
[Architecture](documentation/architecture.md) ·
[Write a plugin](documentation/plugins/README.md) ·
[Contributing](CONTRIBUTING.md)

</div>

---

## What it does

|                                  |                                                                                                                                                                                                                                                                       |
|----------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **A validated history**          | Every transaction and balance across time, each one traceable to the file (hash), page and line it came from. Every statement is reconciled: it adds up, it does not, or it cannot be verified. A coverage report shows which periods you have and which are missing. |
| **An income-tax working report** | For natural persons in Colombia (DIAN), per taxable year, ready for you or your accountant. It is *not* tax advice and *not* an official form. Tax rules live in per-year configuration files, never in code.                                                         |
| **A financial profile**          | Income, spending by category, savings rate, net worth over time, liquidity, debt and financial costs. Computed deterministically and explained. No AI involved.                                                                                                       |
| **Budgets and planning**         | Monthly caps per category, period comparisons and a flow diagram of where the money goes.                                                                                                                                                                             |
| **Yours to extend**              | Plugins add statement parsers, export formats, colour themes, screens and widgets, keyboard-shortcut actions, settings, and data of their own, and every shortcut is rebindable. Nothing external runs until you approve that exact file.                                                                                       |

> **Status:** active development, not released yet. The desktop app already imports and reconciles
> statements from Bancolombia (savings, cards and funds), Nu (account and card) and Acciones y Valores;
> it shows a dashboard, a financial profile and a working income-tax report with CSV/XLSX export.
> Form 220 income certificates are partially supported (parser, storage and payroll cross-check).

## Why you can trust it

- **Everything stays on your machine.** It works fully offline. No telemetry, no analytics, no account.
- **Nothing is imported silently wrong.** A statement that does not reconcile is marked failed.
- **Deterministic.** The same input always gives the same output.
- **Free software.** AGPL-3.0, and the desktop app is complete and free.

Read the full [philosophy](documentation/philosophy.md).

## Documentation

All of it lives in [`documentation/`](documentation/README.md) and is also published to the repository wiki.

|                                                                                                                                                                                            |                                                              |
|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|--------------------------------------------------------------|
| [Philosophy](documentation/philosophy.md)                                                                                                                                                  | What Arqueo is for and the principles behind every decision. |
| [Architecture](documentation/architecture.md)                                                                                                                                              | The hexagonal layout, the modules and how data flows.        |
| [Plugins](documentation/plugins/README.md)                                                                                                                                                 | What a plugin can add and how it is loaded.                  |
| [Getting started with plugins](documentation/plugins/getting-started.md)                                                                                                                   | Build, install and approve your first plugin.                |
| [Plugin API reference](documentation/plugins/api-reference.md)                                                                                                                             | Every type of the plugin contract.                           |
| [Parsers](documentation/plugins/parsers.md), [Themes](documentation/plugins/themes.md), [Actions](documentation/plugins/actions-and-shortcuts.md), [Views](documentation/plugins/views.md) | One guide per kind of contribution.                          |
| [Security and approval](documentation/plugins/security.md)                                                                                                                                 | What the approval protects, and what it cannot.              |

## Privacy

- Everything runs locally and works fully offline. **No telemetry, no analytics.** The application
  makes no network connection unless you explicitly enable synchronization (a future, optional
  feature).
- Your PDFs are never copied, moved, renamed or deleted by the application.
- PDF passwords are never stored in files, logs or the database. They are read from the
  `FINANCIAL_PDF_PASSWORD` environment variable (or asked for).
- Personal data found in documents (ID numbers, addresses, phone numbers) is not persisted.
- This repository must contain no secrets, no real data and no PDFs (see `.gitignore`).

## Free software and hosted service

Arqueo is free software under the [GNU AGPL-3.0](LICENSE). The desktop app is free and works offline:
importing, validation, history, tax report, profile and export all work without an account, without
a connection and without limits. Functions are never removed from the local app to push a paid plan.

In the future there will be an optional paid **hosted service** ("Arqueo Cloud"): encrypted cloud
backup and sync between devices. You pay for storage and convenience, not for analysis features. The
server will live in this same public repository and can be self-hosted. Only the operational side of
the hosted service (infrastructure, secrets, deployment configuration, payment integration) stays
private.

## Architecture

Strict hexagonal architecture, enforced by ArchUnit tests that fail the build:

```
domain  <-  application  <-  infrastructure/*
```

| Module                                              | Role                                                                                                                                           |
|-----------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------|
| `features/<feature>/api`                            | Per feature: canonical model, input ports (`api`), output ports (`spi`), exceptions, pure utilities (package `domain.<feature>`). Depends on nothing. |
| `features/<feature>/plugin`                         | Per feature: the use cases (import, queries, classification, analytics, tax, profile, portfolio, certificates...) and the `<Feature>Plugin` class that builds them from kernel services. |
| `features/shared`                                   | The microkernel: `api` holds the plugin contracts and the shared financial vocabulary, `plugin` holds the engine (lifecycle, services, extension points, events). |
| `infrastructure/driven-adapters/pdf-pdfbox`         | PDF text extraction with coordinates (Apache PDFBox).                                                                                          |
| `infrastructure/driven-adapters/parsers-*`          | One plugin module per institution (`parsers-bancolombia`, `parsers-nu`, `parsers-accival`) plus `parsers-certificate` for the Form 220 parser. |
| `infrastructure/driven-adapters/persistence-sqlite` | Repositories on SQLite.                                                                                                                        |
| `infrastructure/driven-adapters/plugin-host`        | Loads approved plugin JARs, each in its own class loader, and isolates their failures.                                                         |
| `infrastructure/driven-adapters/secrets`            | Secret storage (OS keychain, or ask the user).                                                                                                 |
| `infrastructure/driven-adapters/tax-parameters`     | Tax parameter templates per year, with a status per value (confirmed, unconfirmed or empty).                                                   |
| `infrastructure/driven-adapters/export`             | CSV / XLSX table export.                                                                                                                       |
| `infrastructure/entry-points/javafx`                | JavaFX desktop UI: `app` (launcher, composition root), `ui-shell` (window frame) and one `ui-*` plugin per view. |
| `infrastructure/entry-points/plugin-gateway`        | The read ports plugins call, served from the use cases (plugins drive the application like the UI does).                                       |
| `libs/ui-kit`                                       | Shared JavaFX look and feel, charts, themes and async helpers.                                                                                 |
| `libs/plugin-api`                                   | The contract between the application and user plugins: its own model and ports, no dependency on the domain.                                   |
| `libs/plugin-api-ui`, `plugin-runner`, `plugin-testkit` | The JavaFX part of the contract, the child-JVM runner for widget-only plugins, and the test kit for plugin authors.                        |
| `tools/fixtures`                                    | Test tooling: fixture anonymization and generation (not shipped).                                                                              |
| `tools/diagnostics`                                 | Developer diagnostics for PDF extraction, parsing and import (not shipped).                                                                    |

The module table is summarised from the [architecture guide](documentation/architecture.md), which has the diagrams and
the
details.

Adapters are split into driven adapters (implement the output ports of `domain`) and entry points (drive the use
cases). A plugin that reads data is served by an entry point, `plugin-gateway`; loading plugins is a driven adapter.
Adapters never depend on each other; the wiring happens only in `javafx`.

## Internationalization

All code, comments, logs and documentation are in English. The UI is bilingual (English and
Spanish) from day one: user-visible text lives in `messages_en.properties` /
`messages_es.properties` (each UI module ships its own pair) and a test verifies both define exactly the same keys.

## TODO

Planned or still incomplete. Items the first versions deliberately leave out:

- **Tax report, dividends parser.** Dividends are already supported as hand-entered tax entries; a parser
  for brokerage statements needs a real example of a month that has them.
- **Tax report, independent contractors** (fees, costs, the 60 % flag). Employees only for now.
- **Tax report, DIAN information.** Import the DIAN third-party information file (exógena) or the suggested
  declaration, to compare it with the report.
- **Financial tax certificates** (banks, trusts and brokers), cross-checked with statements. Form 220 income
  certificates and their payroll cross-check already work.
- **Payslips.** Parse payslips, cross-check them with payroll deposits and Form 220, and feed gross income
  and deductions to the financial profile.
- **Tax parameters, official-source review.** The 2025 template ships with a status per value; values still
  marked unconfirmed or empty must be checked against DIAN sources.

## Building

Requirements:

- **JDK 25** (for example [Eclipse Temurin](https://adoptium.net/)). The build uses Gradle
  toolchains (`languageVersion = 25`), so the JDK on your `PATH` does not have to be 25, but a JDK 25
  must be installed where Gradle can find it. Gradle itself needs a JDK (17+) to start.
    - Windows: `winget install EclipseAdoptium.Temurin.25.JDK`
    - Linux: `sdk install java 25-tem` (SDKMAN) or your distribution's package manager
- Git. No separate Gradle installation is needed: use the wrapper.

```bash
./gradlew build        # Linux / macOS
gradlew.bat build      # Windows
```

Self-contained builds (jpackage only builds for the OS it runs on):

```bash
./gradlew :infrastructure:entry-points:javafx:app:jpackageImage      # app folder
./gradlew :infrastructure:entry-points:javafx:app:jpackageInstaller  # Windows .exe (needs WiX 3)
```

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md). Contributions require accepting a Contributor License
Agreement (CLA).

## License

[GNU Affero General Public License v3.0](LICENSE).
