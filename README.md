# Arqueo

Arqueo is a standalone desktop application that reads the bank statements (PDF) your
financial institutions send you and turns them into something you can trust:

1. **Validated history.** Every transaction and balance across time, each one traceable to the
   file (hash), page and line it came from, and each statement reconciled (it adds up, it does not
   add up, or it cannot be verified). A coverage report shows which periods you have and which are
   missing.
2. **Income tax report** (natural person, Colombia, DIAN) per taxable year: a working report for you
   or your accountant. It is *not* tax advice and *not* an official form. Tax rules live in
   per-year configuration files, never in code.
3. **Financial profile and summary**, computed deterministically and explained: income, spending by
   category, savings rate, net worth over time, liquidity, debt and financial costs. No AI involved.

> **Status:** early development. Phase 0 (project skeleton) only: no feature works yet.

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

Arqueo is free software under the [GNU AGPL-3.0](LICENSE). The desktop app is complete and free:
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

| Module | Role |
|---|---|
| `domain` | Canonical model, input ports (`api`), output ports (`spi`), domain exceptions, pure utilities. Depends on nothing. |
| `application` | Use case implementations (tax report, profile calculations). Depends only on `domain`. |
| `infrastructure/driven-adapters/pdf-pdfbox` | PDF text extraction with coordinates (Apache PDFBox). |
| `infrastructure/driven-adapters/statement-parsers` | One parser per statement format. |
| `infrastructure/driven-adapters/persistence-sqlite` | Repositories on SQLite. |
| `infrastructure/driven-adapters/secrets` | Secret storage (OS keychain, or ask the user). |
| `infrastructure/driven-adapters/export` | CSV / XLSX report export. |
| `infrastructure/entry-points/ui-javafx` | JavaFX desktop UI and composition root (`main`). |

Adapters are split into driven adapters (implement the output ports of `domain`) and entry points (drive the use cases). Adapters never depend on each other; the wiring happens only in `ui-javafx`.

## Internationalization

All code, comments, logs and documentation are in English. The UI is bilingual (English and
Spanish) from day one: user-visible text lives in `messages_en.properties` /
`messages_es.properties` and a test verifies both define exactly the same keys.

## TODO

Planned, not built yet. Items the first versions deliberately leave out:

- **Tax report, items that are not in any statement.** Entered by hand as tax entries, with a reference to
  the supporting document, when the user has them: property and vehicles, loans and other debts,
  dependents, housing and student-loan interest, prepaid health, donations, rentals, honoraria,
  occasional gains, foreign pensions, assets abroad (form 160).
- **Tax report, dividends.** A parser for dividends needs a real brokerage statement of a month that
  has one; until then they are entered by hand.
- **Tax report, independent contractors** (fees, costs, the 60 % flag). Employees only for now.
- **Tax report, DIAN information.** Import the DIAN third-party information file (exógena) or the suggested
  declaration, to compare it with the report.
- **Tax certificates.** Yearly certificates of banks, trusts and brokers, cross-checked with statements.
- **Tax parameters.** Official-source check of every yearly value (each value has a status:
  confirmed, unconfirmed or empty to fill by hand).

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

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md). Contributions require accepting a Contributor License
Agreement (CLA).

## License

[GNU Affero General Public License v3.0](LICENSE).
