# Contributing to Arqueo

Thanks for your interest. Arqueo is free software (AGPL-3.0) and contributions are welcome,
under the conditions below.

## Contributor License Agreement (CLA)

Before a pull request can be merged, you must accept the project's Contributor License Agreement.
The CLA lets the maintainers keep licensing flexibility for the project while your contribution
remains available under the AGPL-3.0. A CLA bot on GitHub will ask you to sign when you open your
first pull request. (The bot is configured when the repository is made public.)

## Ground rules

- **No real data, ever.** Do not commit PDFs, real statements, databases, exports, passwords or any
  personal data (ID numbers, addresses, phone numbers, account numbers). Parser tests use
  anonymized fixtures only (extracted text and coordinates serialized to JSON, with personal data
  replaced by fictitious values). Use the fixture anonymization tool provided by the project.
- **Never write a PDF password anywhere** (code, tests, logs, commits). It is read from the
  `FINANCIAL_PDF_PASSWORD` environment variable.
- **Everything in English**: identifiers, comments, Javadoc, log and exception messages, test names,
  commit messages and documentation. The only exception is literals that must match the text of a
  source document (for example a bank's "SALDO ANTERIOR" label); keep those as constants with an
  English name and a comment saying which document they come from.
- **No user-visible text in code.** All UI text goes through the resource bundles
  (`messages_en.properties` and `messages_es.properties`, UTF-8) with stable, descriptive keys.
  Each UI module ships its own pair under `<module>/src/main/resources/.../<name>/i18n/` and lists its base name in
  `META-INF/arqueo/message-bundles`; `ui-core` keeps only the shared texts. A key lives in one bundle only. Both files of
  a pair must define exactly the same keys; a test enforces it. The `domain` module contains no
  user-facing text: exceptions and validations carry an error code and parameters.
- **Money is always `BigDecimal` with a currency.** Never `double`.
- **No global locale.** Each parser defines its own number and date locale.

## Architecture

Respect the dependency rule `domain <- application <- infrastructure`:

- `domain` depends on nothing (no PDFBox, JavaFX, JDBC, POI).
- `application` depends only on `domain`.
- Infrastructure adapters depend on `domain` and never on each other; wiring happens in
  `javafx`.

ArchUnit tests fail the build when the rule is broken.

## Development workflow

```bash
./gradlew build        # compile and run all tests (gradlew.bat on Windows)
```

JDK 25 is required (see the README). Work in small, verifiable steps and keep tax rules out of the
code: they belong in per-year configuration.

## Dependency verification

Gradle checks every downloaded dependency against `gradle/verification-metadata.xml`. After adding or upgrading a
dependency or plugin, regenerate it, review the diff and commit it with the change:

```
./gradlew -I gradle/verification-platforms.init.gradle --write-verification-metadata sha256 build :libs:ui-kit:resolveAllPlatforms
```

The init script records the JavaFX jars of every platform; without it the build fails on the other systems. Gradle only
adds entries: remove the ones of the replaced version by hand.

## Documentation

The guides live in [`documentation/`](documentation/README.md) and are the single source: a workflow publishes them
to the repository wiki on every change to `main` (the wiki needs to be enabled and to have a first page, once).
Edit the pages in the repository, never in the wiki. Keep them in English, with relative links, and update them in
the same pull request as the change they describe (plugin API, architecture, behaviour users see).

## Reporting security or privacy issues

Please do not open a public issue for a problem that could expose users' financial data. Contact
the maintainers privately instead.
